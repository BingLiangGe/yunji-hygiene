package com.yunji.system.context;

import com.google.common.base.Optional;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.enums.LoginClientTypeEnum;
import com.yunji.system.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * SystemContext：系统上下文工具类（静态入口）。
 *
 * 典型用途：
 * 1）在业务代码中随时获取当前登录用户信息（userId/username/userType/belongId等）。
 * 2）快速判断当前用户身份类型（员工/用户/平台代理/站点/代理商等），用于权限分支逻辑。
 * 3）统一封装 TokenService#getUser() 的调用，减少重复代码。
 *
 * 重要说明（务必看）：
 * - 本类是 Spring Bean（@Component），但对外提供的是静态方法。
 * - 通过 @Autowired 的 setTokenService(...) 把 Spring 容器中的 TokenService 注入到 static 变量中，
 *   以便静态方法可以调用 tokenService.getUser()。
 * - getUser() 返回的 LoginInfo 通常来自 ThreadLocal / 请求上下文 / token 解析结果（取决于 TokenService 实现）。
 * - Optional 这里使用的是 Guava 的 Optional（不是 JDK8 Optional）。
 *
 * 潜在风险提示：
 * - 如果 SystemContext 在 Spring 容器初始化完成前就被调用（极端情况），tokenService 可能为 null。
 *   一般 Web 请求进入时容器已启动完成，问题不大，但在单元测试/静态初始化块里要注意。
 *
 * @author : peter-zhu
 * @date : 2024/10/22 14:00
 */
@Component
public class SystemContext {

    /**
     * 静态 TokenService 引用：
     * - 之所以是 static：为了让本类的静态方法可以在任何地方被调用，而无需注入 SystemContext 实例。
     * - 之所以通过 setter 注入：Spring 不能直接 @Autowired static 字段，所以用非静态 setter 间接赋值。
     */
    private static TokenService tokenService;

    /**
     * 将 Spring 容器中的 TokenService 注入到静态字段 tokenService 中。
     *
     * @param tokenService Token 服务，负责从当前请求上下文中解析并返回 LoginInfo
     */
    @Autowired
    protected void setTokenService(TokenService tokenService) {
        SystemContext.tokenService = tokenService;
    }

    /**
     * 获取当前登录用户的 userId。
     *
     * 逻辑：
     * - 先调用 getUser() 获取 LoginInfo（可能为 null）
     * - 若不为 null，则映射为 LoginInfo#getUserId
     * - 若为 null，则返回 null（代表当前无登录上下文或未登录）
     *
     * @return 当前用户ID；无用户上下文时返回 null
     */
    public static Long getUserId() {
        return Optional.fromNullable(getUser())
                .transform(LoginInfo::getUserId)
                .orNull();
    }

    /**
     * 获取当前登录用户的用户名（username）。
     *
     * @return 当前用户名；无用户上下文时返回 null
     */
    public static String getUsername() {
        return Optional.fromNullable(getUser())
                .transform(LoginInfo::getUsername)
                .orNull();
    }

    /**
     * 获取当前登录用户的用户类型编码（userType）。
     *
     * 注意：
     * - 这里返回的是 String（与 UserType 枚举 code 类型一致）
     * - 例如：USER、STAFF、PLATE、SITE、AGENT 等（具体取决于 UserType 定义）
     *
     * @return 用户类型 code；无用户上下文时返回 null
     */
    public static String getUserType() {
        return Optional.fromNullable(getUser())
                .transform(LoginInfo::getUserType)
                .orNull();
    }

    /**
     * 获取当前登录用户完整信息对象（LoginInfo）。
     *
     * 说明：
     * - tokenService.getUser() 一般会从：
     *   1）请求头 token
     *   2）网关/过滤器写入的上下文
     *   3）ThreadLocal
     *   4）Redis/session
     *   等来源解析并构建 LoginInfo。
     *
     * 注意：
     * - 该方法可能返回 null，调用方要做好空判断（本类其它方法已用 Optional 处理）。
     *
     * @return 当前用户 LoginInfo；无用户上下文返回 null
     */
    public static LoginInfo getUser() {
        return tokenService.getUser();
    }

    /**
     * 获取“账号ID”（accountId）的统一口径。
     *
     * 业务含义（从代码推断）：
     * - 如果当前用户是员工（STAFF），账号ID直接取当前用户ID（userId）。
     * - 否则取 belongId（归属ID），也就是“该用户所属的主体/账号/组织”的ID。
     *
     * 常见场景：
     * - 员工账号：员工自己就是账号主体（accountId = userId）
     * - 平台/代理/站点/普通用户：accountId 归属于某个主体（accountId = belongId）
     *
     * @return 账号ID；无用户上下文时返回 null
     */
    public static Long getAccountId() {
        if (isStaff()) {
            return getUserId();
        }
        return getBelongId();
    }

    /**
     * 获取当前用户的“归属ID”（belongId）。
     *
     * belongId 通常代表：
     * - 用户所属的租户/代理/站点/平台主体 ID（具体取决于系统多租户与组织结构设计）
     *
     * @return belongId；无用户上下文时返回 null
     */
    public static Long getBelongId() {
        return Optional.fromNullable(getUser())
                .transform(LoginInfo::getBelongId)
                .orNull();
    }

    /**
     * 获取当前用户的“归属名称”（belongName）。
     *
     * @return belongName；无用户上下文时返回 null
     */
    public static String getBelongName() {
        return Optional.fromNullable(getUser())
                .transform(LoginInfo::getBelongName)
                .orNull();
    }

    /**
     * 获取登录客户端类型（LoginClientTypeEnum）。
     *
     * 常见用途：
     * - 区分 APP/小程序/H5/后台管理端 等，决定某些差异化逻辑（例如返回字段、权限、UI等）。
     *
     * @return 客户端类型枚举；无用户上下文时返回 null
     */
    public static LoginClientTypeEnum getLoginClientType() {
        return Optional.fromNullable(getUser())
                .transform(LoginInfo::getLoginClient)
                .orNull();
    }

    /**
     * 判断当前用户是否是“普通用户(USER)”或“员工(STAFF)”。
     *
     * @return true=是普通用户或员工；false=否
     */
    public static boolean isCustomerOrStaff() {
        return isCustomer() || isStaff();
    }

    /**
     * 判断当前用户是否是普通用户（UserType.USER）。
     *
     * 逻辑：
     * - 将当前用户 userType 与 UserType.USER.getCode() 做 equals 比较
     * - Objects.equals 可安全处理 null（任意一方为 null 不会 NPE）
     *
     * @return true=普通用户；false=不是或未登录
     */
    public static boolean isCustomer() {
        return Objects.equals(
                UserType.USER.getCode(),
                Optional.fromNullable(getUser()).transform(LoginInfo::getUserType).orNull()
        );
    }

    /**
     * 判断当前用户是否是员工（UserType.STAFF）。
     *
     * @return true=员工；false=不是或未登录
     */
    public static boolean isStaff() {
        return Objects.equals(
                UserType.STAFF.getCode(),
                Optional.fromNullable(getUser()).transform(LoginInfo::getUserType).orNull()
        );
    }

    /**
     * 判断当前用户是否是平台代理类型（UserType.PLATE）。
     *
     * @return true=平台用户；false=不是或未登录
     */
    public static boolean isPlate() {
        return Objects.equals(
                UserType.PLATE.getCode(),
                Optional.fromNullable(getUser()).transform(LoginInfo::getUserType).orNull()
        );
    }

    /**
     * 判断当前用户是否是“测试账号/测试状态”。
     *
     * 逻辑：
     * - 从 LoginInfo#getTestStatus 读取测试状态
     * - 若 user 为空，则默认 testStatus=0
     * - testStatus == 1 认为是测试账号
     *
     * 注意：
     * - 这里使用 “1 == xxx” 写法，避免 xxx 为 null 时 NPE（因为 Optional.or(0) 已兜底为 0）
     *
     * @return true=测试账号；false=非测试或未登录
     */
    public static boolean isTest() {
        return 1 == Optional.fromNullable(getUser())
                .transform(LoginInfo::getTestStatus)
                .or(0);
    }

    /**
     * 判断当前用户是否管理员（Admin）。
     *
     * 注意：
     * - 此处通过 LoginInfo#isAdmin() 判断，具体管理员规则由 LoginInfo 决定。
     *
     * 风险提示：
     * - 这里用了 assert loginInfo != null：
     *   1）如果 JVM 未开启 -ea（Enable Assertions），assert 不生效，loginInfo 仍可能为 null，
     *      随后调用 loginInfo.isAdmin() 会抛出 NPE。
     *   2）如果开启 -ea 且 loginInfo 为 null，会抛 AssertionError。
     *
     * 建议（仅说明，不改你原逻辑）：
     * - 生产环境更稳妥做法是显式判空并返回 false 或抛业务异常。
     *
     * @return true=管理员；false=不是管理员（若无用户上下文可能抛异常/NPE，取决于 assert 是否开启）
     */
    public static boolean isAdmin() {
        LoginInfo loginInfo = Optional.fromNullable(getUser()).orNull();
        assert loginInfo != null;
        return loginInfo.isAdmin();
    }

    /**
     * 判断当前用户是否站点（UserType.SITE）。
     *
     * @return true=站点用户；false=不是或未登录
     */
    public static boolean isSite() {
        return Objects.equals(
                UserType.SITE.getCode(),
                Optional.fromNullable(getUser()).transform(LoginInfo::getUserType).orNull()
        );
    }

    /**
     * 判断当前用户是否代理商（UserType.AGENT）。
     *
     * @return true=代理用户；false=不是或未登录
     */
    public static boolean isAgent() {
        return Objects.equals(
                UserType.AGENT.getCode(),
                Optional.fromNullable(getUser()).transform(LoginInfo::getUserType).orNull()
        );
    }
}
