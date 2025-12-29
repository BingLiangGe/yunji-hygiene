package com.yunji.base.business;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.service.MemberService;
import com.yunji.base.service.StaffService;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.constant.CacheCode;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.model.domain.MemberDO;
import com.yunji.common.model.dto.AuthWechatDTO;
import com.yunji.common.model.dto.LoginBody;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.dto.WechatLoginBody;
import com.yunji.common.model.enums.LoginClientTypeEnum;
import com.yunji.common.model.enums.LoginMethodTypeEnum;
import com.yunji.common.model.vo.LoginResponseVO;
import com.yunji.common.utils.SecurityTools;
import com.yunji.common.utils.StringUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.common.utils.http.HttpUtils;
import com.yunji.system.context.SystemContext;
import com.yunji.system.service.ISysUserService;
import com.yunji.system.service.SysLoginService;
import com.yunji.system.service.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.yunji.common.constant.General.TOKEN_PREFIX;

/**
 * @author : peter-zhu
 * @date : 2025/8/4 17:56
 * @description : TODO
 */
@Component
public class UserLoginBusiness extends BaseBusiness {
    @Resource
    private MemberService memberService;
    @Resource
    private StaffService staffService;
    @Resource
    private ISysUserService sysUserService;
    @Value("${wechat.wechat.access:https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code}")
    private String wechatAccess;
    @Value("${wechat.member.appid:xxx}")
    private String memberAppid;
    @Value("${wechat.member.secret:xxx}")
    private String memberSecret;
    @Value("${wechat.staff.appid:xxx}")
    private String staffAppid;
    @Value("${wechat.staff.secret:xxx}")
    private String staffSecret;
    @Value("${yunji.user.avatar:https://xxx.packifys.com/profile/upload/2024/02/18/0{}.png}")
    private String avatar;
    private static final String DEFAULT_NICKNAME = "微信用户";
    private static final Long DEFAULT_GENDER = 0L;
    @Resource
    private TokenService tokenService;
    @Resource
    private SysLoginService sysLoginService;

    public LoginInfo getAndValidate(Object dto, LoginMethodTypeEnum loginMethodTypeEnum) {
        return sysLoginService.getAndValidate(dto, loginMethodTypeEnum);
    }

    public LoginResponseVO loginByPwd(LoginBody loginBody) {
        return sysLoginService.loginByPwd(loginBody);
    }

    public LoginResponseVO loginByWechat(WechatLoginBody dto) {
        LoginInfo loginInfo = getAndValidate(dto, LoginMethodTypeEnum.OPEN_ID);
        return new LoginResponseVO(loginInfo.getUserId(), loginInfo, TOKEN_PREFIX, tokenService.createToken(loginInfo));
    }

    public Map<String, Object> authByWechat(AuthWechatDTO wechat) {
        logs.info("[微信登录] 参数: {}", wechat);
        //通过小程序appid+小程序appSecret+登陆code去获取session_key 和 openid
        boolean customer = LoginClientTypeEnum.CUSTOMER_APP.name().equals(wechat.getLoginClientType());
        String url = String.format(wechatAccess, customer ? memberAppid : staffAppid, customer ? memberSecret : staffSecret, wechat.getCode());
        String s = HttpUtils.get(url);
        JSONObject result = JSONObject.parseObject(s);
        Assert.isTrue(result.containsKey("session_key"),
                StringUtils.format("code :[{}], errmsg :[{}]", result.getString("errcode"), result.getString("errmsg")));
        //解析微信登陆信息
        String sessionKey = result.getString("session_key");
        String openid = result.getString("openid");
        String unionid = result.getString("unionid");
        logs.info("UserLoginBusiness loginStaffByWechat rs:{},jsonStr:{}", result, s);
        //查询登陆的手机号
        JSONObject phoneInfo = SecurityTools.decryptAes(wechat.getPhoneEncryptedData(), sessionKey, wechat.getPhoneIv());
        String phone = BeanUtils.isNull(phoneInfo) ? "" : phoneInfo.getString("phoneNumber");
        String loginToken = wechat.getLoginClientType() + "_" + IdUtil.fastSimpleUUID();
        String loginKey = CacheCode.WECHAT_LOGIN_TOKEN + openid;
        redisCache.set(loginKey, loginToken);
        redisCache.expire(loginKey, 30, TimeUnit.MINUTES);
        List<String> userTypes;
        // 只有客户第一次登录需要注册
        if (customer) {
            userTypes = Lists.newArrayList(UserType.USER.getCode());
            MemberDO member = memberService.selectMember(phone);
            if (member == null) registerUmsMember(wechat, sessionKey, openid, unionid, phone);
        } else
            userTypes = getUserTypes(phone);
        return ImmutableMap.of("phone", phone, "openid", openid, "unionid", unionid == null ? "NONE" : unionid,
                "userTypes", userTypes, "loginToken", loginToken);
    }

    private void registerUmsMember(AuthWechatDTO wechat, String sessionKey, String openid, String unionid, String phone) {
        MemberDO temp = new MemberDO();
        temp.setCreateTime(new Date());
        temp.setStatus(0);
        temp.setPhone(phone);
        String nickName = null;
        Long gender = null;
        Map<String, Object> userInfoMap = JSONObject.parseObject(wechat.getUserInfo());
        if (BeanUtils.isNotNull(userInfoMap)) {
            nickName = String.valueOf(userInfoMap.get("nickName"));
            gender = Long.parseLong(String.valueOf(userInfoMap.get("gender")));
        } else {
            String encrypt = wechat.getUserinfoEncryptedData();
            String iv = wechat.getUserinfoEncryptedData();
            if (BeanUtils.isNotNull(encrypt) && BeanUtils.isNotNull(iv)) {
                JSONObject userInfo = SecurityTools.decryptAes(encrypt, sessionKey, iv);
                if (BeanUtils.isNotNull(userInfo)) {
                    nickName = userInfo.getString("nickName");
                    gender = Long.parseLong(userInfo.getString("gender"));
                }
            }
        }
        temp.setName(BeanUtils.isNotNull(nickName) ? nickName : DEFAULT_NICKNAME);
        temp.setGender(BeanUtils.isNotNull(gender) ? gender : DEFAULT_GENDER);
        // 使用当前时间获取头像
        long time = System.currentTimeMillis();
        long i = time % 6;
        temp.setAvatar(StringUtils.format(avatar, i));
        temp.setOpenid(openid);
        temp.setUnionid(unionid);
        memberService.insertMember(temp);
    }

    public List<String> getUserTypes(String phone) {
        List<String> list = new ArrayList<>();
        if (sysUserService.isExistUser(phone, UserType.AGENT.getCode())) list.add(UserType.AGENT.getCode());
        if (sysUserService.isExistUser(phone, UserType.SITE.getCode())) list.add(UserType.SITE.getCode());
        if (staffService.getByPhone(phone) != null) list.add(UserType.STAFF.getCode());
        return list;
    }

    public MemberDO getWechatUser() {
        return BaseCache.getMember(SystemContext.getUserId());
    }
}