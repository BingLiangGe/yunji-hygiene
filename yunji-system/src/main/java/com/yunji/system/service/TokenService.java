package com.yunji.system.service;

import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.enums.LoginClientTypeEnum;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.common.utils.http.ServletUtils;
import com.yunji.common.utils.ip.AddressUtils;
import com.yunji.common.utils.ip.IpUtils;
import com.yunji.system.context.SystemUtil;
import eu.bitwalker.useragentutils.UserAgent;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestContextHolder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.yunji.common.constant.CacheCode.AUTH_TOKEN_KEY;
import static com.yunji.common.constant.Constants.LOGIN_USER_KEY;
import static com.yunji.common.constant.Constants.STR_NULL;
import static com.yunji.common.constant.General.TOKEN_PREFIX;

/**
 * TokenService：Token 验证与管理服务（JWT + Redis）。
 *
 * 整体设计思路（非常关键）：
 * 1）客户端登录成功后：
 *    - 服务器生成一个 JWT（只在 JWT 的 Claims 里放一个 tokenKey 指针，而不是把完整用户信息塞进 JWT）
 *    - 同时把 LoginInfo（完整登录态信息）以 tokenKey 为 key 写入 Redis，并设置过期时间 expireTime（天）
 *
 * 2）客户端后续请求：
 *    - 携带 header 中的 token（一般是 "Bearer xxx"）
 *    - 服务端解析 JWT 得到 tokenKey
 *    - 再用 tokenKey 从 Redis 取出 LoginInfo，作为当前请求用户上下文
 *
 * 这样做的好处：
 * - JWT 不存敏感信息，泄露风险降低
 * - 可以在 Redis 中随时“踢下线/失效 token”（删除 Redis key 即可）
 * - 可以随时更新登录态（例如更新权限、昵称、归属信息等）并立即生效
 *
 * 注意：
 * - 这里的“tokenKey”是 Redis Key（包含客户端类型/归属/用户类型/用户ID等维度），用于隔离不同端/不同主体登录态。
 * - JWT 本身没有过期时间字段（此实现里未设置 exp），真正的过期依赖 Redis TTL。
 *
 * @author yunji
 */
@Slf4j
@Component
public class TokenService {

    /** 独立 logger（与 @Slf4j 的 log 并存）。当前代码里主要用 logs.warn(...) */
    private static final Logger logs = LoggerFactory.getLogger(TokenService.class);

    /**
     * token 在请求头中的 header 名称（来自配置 token.header）
     * 例如常见配置：Authorization
     */
    @Value("${token.header}")
    private String header;

    /**
     * JWT 签名秘钥（来自配置 token.secret）
     * - 用于签发 JWT 和解析 JWT
     * - 生产环境必须足够复杂且保密
     */
    @Value("${token.secret}")
    private String secret;

    /**
     * 登录态有效期：单位=天（来自配置 token.expireTime）
     * - 默认你注释写的是一个月：即 30（具体看配置）
     * - 这个有效期是 Redis 缓存 TTL 的天数
     */
    @Value("${token.expireTime}")
    private int expireTime;

    /**
     * 刷新阈值（变量名 GAS_INTERVAL，实际含义：距离 tokenCreateTm 超过多少天就刷新一次）。
     *
     * 注意：
     * - 代码注释写“相差不足20分钟自动刷新”，但实现是按“天”计算，阈值=20天。
     * - 这属于“注释与实现不一致”的典型风险点（这里不改逻辑，只解释清楚）。
     */
    private static final int GAS_INTERVAL = 20;

    /**
     * 当前请求对象（Spring 注入）。
     * - 用于从请求头中取 token
     * - 注意：HttpServletRequest 是 request scope，Spring 会注入代理对象，线程安全由框架保证
     */
    @Resource
    private HttpServletRequest request;

    // ===========================
    // 1）TokenKey（Redis Key）生成
    // ===========================

    /**
     * 根据“tokenKey片段”拼接出最终 Redis Key。
     *
     * 使用场景：
     * - 删除登录态：delLoginUser(String token) 里会调用 getTokenKey(token)
     *
     * 注意：
     * - 这里的 tokenKey 参数名叫 tokenKey，但调用者可能传的是“uuid / 业务tokenKey片段”等
     * - 最终都统一加上 AUTH_TOKEN_KEY 前缀，形成完整 Redis Key
     *
     * @param tokenKey tokenKey片段（可能是 uuid 或已生成的 tokenKey）
     * @return Redis Key：AUTH_TOKEN_KEY + tokenKey
     */
    public static String getTokenKey(String tokenKey) {
        return AUTH_TOKEN_KEY + tokenKey;
    }

    /**
     * 根据登录维度生成 tokenKey（Redis Key）。
     *
     * Key 结构（便于理解）：
     * AUTH_TOKEN_KEY + <clientType>_<belongId>_<userType>_<userId>
     *
     * 维度说明：
     * - clientType：登录端类型（APP/H5/ADMIN/小程序等，取决于 LoginClientTypeEnum）
     * - belongId：归属主体 ID（租户/代理/站点/平台主体等）
     * - userType：用户类型（员工/用户/站点/代理等）
     * - userId：用户主键
     *
     * “*” 通配含义：
     * - 入参为 null 时使用 "*"，主要用于 deleteByPattern 做模糊删除
     *
     * @param typeEnum 登录端类型（可能为 null）
     * @param belongId 归属主体ID（可能为 null）
     * @param userType 用户类型code（可能为 null）
     * @param userId   用户ID（可能为 null）
     * @return 拼接后的 Redis Key
     */
    public static String getTokenKey(LoginClientTypeEnum typeEnum, Long belongId, String userType, Long userId) {
        String typeKey = typeEnum == null ? "*" : typeEnum.name();
        String userTypeKey = userType == null ? "*" : userType;
        String userIdKey = userId == null ? "*" : userId.toString();
        String belongIdKey = belongId == null ? "*" : belongId.toString();
        return AUTH_TOKEN_KEY + typeKey + "_" + belongIdKey + "_" + userTypeKey + "_" + userIdKey;
    }

    /**
     * 根据 belongId 批量踢出（删除）该主体下的所有 token（按模式匹配删除）。
     *
     * 典型场景：
     * - 租户被禁用/主体被注销/代理被停用 -> 需要踢掉该主体下所有登录态
     *
     * 实现方式：
     * - deleteByPattern(getTokenKey(null, belongId, null, null))
     * - 这里 clientType/userType/userId 都传 null -> 生成带 "*" 的模式 key
     *
     * @param belongId 归属主体ID
     */
    public static void removeByBelongId(Long belongId) {
        if (belongId != null) {
            SystemUtil.redisCache().deleteByPattern(getTokenKey(null, belongId, null, null));
        }
    }

    /**
     * 根据 belongId 列表批量踢下线。
     *
     * @param belongIds belongId 列表
     */
    public static void removeByBelongIds(List<Long> belongIds) {
        if (!CollectionUtils.isEmpty(belongIds)) {
            for (Long belongId : belongIds) {
                removeByBelongId(belongId);
            }
        }
    }

    /**
     * 根据 userType + userId 踢下线（删除所有端的登录态，按模式匹配）。
     *
     * 典型场景：
     * - 某个用户被禁用/密码重置/强制下线
     *
     * @param userType 用户类型 code（不能为空）
     * @param userId   用户ID（不能为空）
     */
    public static void removeByUserId(String userType, Long userId) {
        if (userId != null && userType != null) {
            SystemUtil.redisCache().deleteByPattern(getTokenKey(null, null, userType, userId));
        }
    }

    // ===========================
    // 2）Token 刷新与创建
    // ===========================

    /**
     * 刷新 Token 对应的 Redis 登录态（延长有效期）。
     *
     * 实现要点：
     * - 更新 LoginInfo 的登录时间 loginTime、tokenCreateTm
     * - 再以 tokenKey 为 key，把 LoginInfo 重新写入 Redis，并设置 TTL=expireTime 天
     *
     * 作用：
     * - 类似“续期”机制：只要在阈值范围内使用，就可以继续维持登录态
     *
     * @param info 登录信息（必须包含 tokenKey）
     */
    public void refreshToken(LoginInfo info) {
        LocalDateTime now = LocalDateTime.now();
        // 登录时间：可用于后台展示“最后一次登录/活动时间”
        info.setLoginTime(now);
        // token 创建时间：用于后续 verifyToken 判断是否需要刷新
        info.setTokenCreateTm(now);

        String tokenKey = info.getTokenKey();
        // 将 loginUser（LoginInfo）写入 Redis，并设置过期时间
        SystemUtil.redisCache().set(tokenKey, info, expireTime, TimeUnit.DAYS);
    }

    /**
     * 创建 JWT Token，并把 LoginInfo 写入 Redis。
     *
     * 关键流程：
     * 1）生成 tokenKey（包含 clientType/belongId/userType/userId）
     * 2）设置 User-Agent / IP / 地理位置等信息写回 LoginInfo（用于审计/登录记录）
     * 3）构建 JWT Claims：仅放一个 LOGIN_USER_KEY -> tokenKey（指针）
     * 4）生成 JWT（HS512 + secret）
     * 5）将 tokenValue 写入 LoginInfo
     * 6）refreshToken(info)：把 LoginInfo 持久到 Redis 并设置 TTL
     *
     * @param info 登录用户信息（调用方应提前填好 userId/userType/belongId/loginClient 等关键字段）
     * @return 返回签发后的 JWT token 字符串
     */
    public String createToken(LoginInfo info) {
        // 生成 Redis key（tokenKey）并存入 LoginInfo
        info.setTokenKey(getTokenKey(info.getLoginClient(), info.getBelongId(), info.getUserType(), info.getUserId()));

        // 采集并设置登录环境信息（IP/地理位置/浏览器/OS）
        setUserAgent(info);

        // Claims：JWT 载荷，这里只存 tokenKey 的引用（指针）
        Map<String, Object> claims = new HashMap<>();
        claims.put(LOGIN_USER_KEY, info.getTokenKey());

        // 生成 JWT token
        String token = createToken(claims);

        // 记录 token 字符串到 LoginInfo（方便返回/日志/审计）
        info.setTokenValue(token);

        // 写入 Redis（真正的登录态在 Redis）
        refreshToken(info);

        return token;
    }

    /**
     * 从 Claims 生成 JWT Token。
     *
     * 签名算法：
     * - HS512（对称签名，使用 secret）
     *
     * 注意：
     * - 此处没有设置 exp（过期时间）等标准字段
     * - 因此 JWT 本身“理论上永久有效”，但因为你每次解析后都要去 Redis 拿 LoginInfo，
     *   Redis 过期/删除后即认为无效，从业务上实现“可控过期”。
     *
     * @param claims JWT 载荷
     * @return JWT token
     */
    private String createToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    /**
     * 解析 JWT Token 得到 Claims（载荷）。
     *
     * @param token JWT 字符串（不含 Bearer 前缀）
     * @return Claims
     * @throws io.jsonwebtoken.JwtException 当 token 无效/签名不匹配/格式错误时抛异常
     */
    private Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    // ===========================
    // 3）获取/验证登录态
    // ===========================

    /**
     * 获取当前请求对应的登录用户信息（LoginInfo）。
     *
     * 流程：
     * 1）从请求头读取 token（getToken）
     * 2）解析 token -> claims
     * 3）从 claims 取出 tokenKey（LOGIN_USER_KEY）
     * 4）用 tokenKey 去 Redis 取 LoginInfo 并返回
     *
     * @return LoginInfo；如果没有 token / token 无效 / Redis 无数据，则返回 null
     */
    public LoginInfo getLoginUser() {
        // 获取请求携带的令牌（已处理 Bearer 前缀）
        String token = getToken();
        if (BeanUtils.isNull(token)) {
            return null;
        }
        try {
            Claims claims = parseToken(token);

            // JWT 中只存了 tokenKey（Redis Key），用它去 Redis 拿完整登录态
            String tokenKey = (String) claims.get(LOGIN_USER_KEY);
            return SystemUtil.redisCache().get(tokenKey);
        } catch (Exception e) {
            // 解析异常通常包括：token 过期/签名不对/格式不对/secret 不匹配等
            logs.warn("获取用户信息异常'{}'", e.getMessage());
        }
        return null;
    }

    /**
     * 验证 Token 是否需要刷新（续期）。
     *
     * 代码实现说明：
     * - 取 loginInfo.getTokenCreateTm() 与当前时间 now 的“天数差”
     * - 如果天数差 > GAS_INTERVAL（20天），则 refreshToken(loginInfo) 重新写入 Redis 并续期
     *
     * 注意：
     * - 注释写“相差不足20分钟自动刷新”，但实现是按天判断并且是“超过20天刷新”
     * - 如果你真正想要“20分钟内刷新”，应该改为 MINUTES 并设置阈值为 20（这里仅解释不修改）
     *
     * @param loginInfo 登录信息（必须不为 null 且 tokenCreateTm 已初始化）
     */
    public void verifyToken(LoginInfo loginInfo) {
        LocalDateTime tokenCreateTm = loginInfo.getTokenCreateTm();
        LocalDateTime now = LocalDateTime.now();

        // 计算 tokenCreateTm 与 now 的天数差（绝对值）
        long days = Math.abs(ChronoUnit.DAYS.between(tokenCreateTm, now));

        // 超过阈值则刷新（续期）
        if (days > GAS_INTERVAL) {
            refreshToken(loginInfo);
        }
    }

    /**
     * 更新用户身份信息（本质：重新写入 Redis 并续期）。
     *
     * 使用场景：
     * - 修改了 LoginInfo 里的字段（例如权限、昵称、归属信息等），希望立即生效
     *
     * @param loginUser 登录用户信息（必须包含 tokenKey）
     */
    public void setLoginUser(LoginInfo loginUser) {
        // 任何关键参数为空则直接返回，避免写入错误 key
        if (BeanUtils.isNull(loginUser) || BeanUtils.isNull(loginUser.getTokenKey())) {
            return;
        }
        refreshToken(loginUser);
    }

    /**
     * 删除指定 token 对应的登录态信息（从 Redis 删除）。
     *
     * 说明：
     * - 这里的参数名叫 token，但实际用法是：拼接 getTokenKey(token)
     * - 如果调用方传入的是“tokenKey片段/uuid”，那么 getTokenKey(token) 才是最终 Redis Key
     *
     * 典型场景：
     * - 退出登录
     * - 手动踢下线（传入 tokenKey 片段）
     *
     * @param token tokenKey片段（或其他可拼成 Redis Key 的字符串）
     */
    public void delLoginUser(String token) {
        if (BeanUtils.isNull(token)) {
            return;
        }
        String userKey = getTokenKey(token);
        SystemUtil.redisCache().delete(userKey);
    }

    // ===========================
    // 4）登录环境信息采集（UA/IP/位置）
    // ===========================

    /**
     * 设置用户代理信息（User-Agent / IP / 地理位置 / 浏览器 / 操作系统）。
     *
     * 数据来源：
     * - User-Agent：从当前请求头 "User-Agent" 获取
     * - IP：IpUtils.getIpAddr()（通常会处理 X-Forwarded-For 等代理头）
     * - 地理位置：AddressUtils.getRealAddressByIP(ip)（一般是离线库/第三方接口解析）
     *
     * 写入字段（LoginInfo）：
     * - ipaddr：IP 地址
     * - loginLocation：IP 对应的地理位置（城市/省份等）
     * - browser：浏览器名称
     * - os：操作系统名称
     *
     * @param info 登录信息对象（会被就地修改）
     */
    public void setUserAgent(LoginInfo info) {
        // 解析浏览器/操作系统信息
        UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));

        // 获取客户端 IP（通常考虑了代理）
        String ip = IpUtils.getIpAddr();

        // 写入 LoginInfo
        info.setIpaddr(ip);
        info.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
        info.setBrowser(userAgent.getBrowser().getName());
        info.setOs(userAgent.getOperatingSystem().getName());
    }

    // ===========================
    // 5）从请求中提取 Token
    // ===========================

    /**
     * 从请求头中获取 Token（并处理 TOKEN_PREFIX 前缀）。
     *
     * 防御性处理：
     * - 先调用 RequestContextHolder.currentRequestAttributes()
     *   用于判断当前线程是否存在 Web 请求上下文：
     *   1）如果在异步线程/定时任务/非 Web 场景调用，可能抛异常
     *   2）捕获异常后返回 null，避免 NPE
     *
     * Token 获取与清洗流程：
     * 1）从 request.getHeader(header) 读取 token 字符串
     * 2）如果 token 以 TOKEN_PREFIX 开头（例如 "Bearer "），则去掉前缀
     * 3）返回纯 JWT 字符串
     *
     * @return JWT 字符串（不含 Bearer 前缀）；无请求上下文或无 token 返回 null
     */
    private String getToken() {
        try {
            // 若当前线程没有请求上下文，会抛异常
            RequestContextHolder.currentRequestAttributes();
        } catch (Exception e) {
            return null;
        }

        // 从请求头读取 token（header 名称由配置 token.header 决定）
        String token = request.getHeader(header);

        // 如果 token 形如 "Bearer xxxxx"，则去掉前缀 "Bearer "
        if (BeanUtils.isNotNull(token) && token.startsWith(TOKEN_PREFIX)) {
            token = token.replace(TOKEN_PREFIX, STR_NULL);
        }
        return token;
    }

    // ===========================
    // 6）对外便捷方法：获取当前用户
    // ===========================

    /**
     * 获取当前请求的用户信息（LoginInfo）。
     *
     * 与 getLoginUser() 的差异：
     * - 逻辑几乎一致，只是异常日志文案不同（这里写了“员工用户”）
     * - 你系统里可能区分“员工端/用户端”的调用路径，所以打印不同日志
     *
     * 流程：
     * 1）读取请求头 token
     * 2）解析 JWT -> tokenKey
     * 3）Redis 获取 LoginInfo
     *
     * @return LoginInfo；无 token / 解析失败 / Redis 无数据 => null
     */
    public LoginInfo getUser() {
        // 获取请求携带的令牌
        String token = getToken();
        try {
            if (BeanUtils.isNull(token)) {
                return null;
            }

            Claims claims = parseToken(token);

            // 从 claims 获取 tokenKey（Redis Key）
            String tokenKey = (String) claims.get(LOGIN_USER_KEY);

            // 从 Redis 取回完整登录信息
            return SystemUtil.redisCache().get(tokenKey);
        } catch (Exception e) {
            logs.warn("【员工用户】获取解析Token异常'{}'", e.getMessage());
        }
        return null;
    }
}
