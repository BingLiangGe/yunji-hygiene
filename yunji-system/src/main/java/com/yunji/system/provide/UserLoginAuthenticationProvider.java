package com.yunji.system.provide;

import com.yunji.common.cache.RedisCache;
import com.yunji.common.constant.CacheCode;
import com.yunji.common.enums.common.UserStatus;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.exception.user.UserPasswordNotMatchException;
import com.yunji.common.exception.user.UserPasswordRetryLimitExceedException;
import com.yunji.common.model.dto.*;
import com.yunji.common.utils.MessageUtils;
import com.yunji.common.utils.SecurityUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.context.SystemUtil;
import com.yunji.system.service.ISysUserService;
import com.yunji.system.service.SysPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static com.yunji.common.constant.CacheCode.SMS_KEY;

/**
 * @author : peter-zhu
 * @date : 2025/7/31 12:51
 * @description : TODO
 **/
@Slf4j
@Service
public class UserLoginAuthenticationProvider implements AuthenticationProvider {
    @Autowired
    private ISysUserService userService;
    @Value(value = "${user.password.maxRetryCount}")
    private int maxRetryCount;
    @Value(value = "${user.password.lockTime}")
    private int lockTime;
    @Autowired
    private SysPermissionService permissionService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        UserLoginToken token = (UserLoginToken) authentication;
        Object credentials = token.getCredentials();
        LoginInfo loginInfo;
        //List<GrantedAuthority> authorities;
        // 三种方式可以改为策略 目前就一个地方调用 多个地方需要改为策略
        switch (token.getLoginMethodType()) {
            case PWD:
                LoginBody pwd = (LoginBody) credentials;
                loginInfo = getLoginInfo(pwd.getUsername(), pwd.getUserType());
                pwdValidate(loginInfo.getUsername(), pwd.getPassword(), loginInfo.getPassword());
                loginInfo.setLoginClient(pwd.getLoginClient());
                break;
            case SMS:
                SmsLoginBody sms = (SmsLoginBody) credentials;
                smsValidate(sms);
                loginInfo = getLoginInfo(sms.getNumber(), sms.getUserType());
                loginInfo.setLoginClient(sms.getLoginClient());
                break;
            case OPEN_ID:
                boolean noAuth = false;
                WechatLoginBody wechat;
                if (credentials instanceof WechatNoAuthBody) {
                    WechatNoAuthBody wn = (WechatNoAuthBody) credentials;
                    noAuth = wn.isNoAuth();
                    wechat = wn.getWechatLoginBody();
                } else
                    wechat = (WechatLoginBody) credentials;
                String openid = wechat.getOpenid();
                if (!noAuth)
                    wechatValidate(openid, wechat.getLoginToken());
                loginInfo = getLoginInfo(wechat.getPhone(), wechat.getUserType());
                loginInfo.setOpenid(openid);
                loginInfo.setUnionid(wechat.getUnionid());
                userService.updateOpenId(loginInfo);
                loginInfo.setLoginClient(wechat.getLoginClient());
                break;
            default:
                throw new ServiceException("不存在的登陆方式");
        }
        loginInfo.setLoginMethod(token.getLoginMethodType());
        return new UserLoginToken(loginInfo);
    }

    public LoginInfo getLoginInfo(String username, String userType) {
        ServiceException.throwException(UserType.getText(userType) == null, "不支持的用户类型");
        LoginInfo loginInfo = userService.getLoginInfo(username, userType);
        Set<String> menuPermission = permissionService.getMenuPermission(loginInfo);
        loginInfo.setPermissions(menuPermission);
        if (BeanUtils.isNull(loginInfo)) {
            throw new ServiceException(MessageUtils.message("user.not.exists"));
        } else if (UserStatus.DISABLE.getCode().equals(loginInfo.getStatus())) {
            throw new ServiceException(MessageUtils.message("user.blocked"));
        } else if (loginInfo.isAgentOrSite() && !loginInfo.isMaster() && loginInfo.getBelongId() != null
                && userService.isMasterStatusDisable(loginInfo.getBelongId())) {
            throw new ServiceException(MessageUtils.message("user.blocked"));
        } else if (loginInfo.isSiteOrStaff() && loginInfo.getBelongId() != null) {
            boolean masterStatusDisable = userService.isMasterStatusDisable(loginInfo.getBelongId());
            if (!masterStatusDisable)
                masterStatusDisable = userService.isMasterStatusDisable(userService.getParentBelong(loginInfo.getBelongId()));
            if (masterStatusDisable)
                throw new ServiceException(MessageUtils.message("user.blocked"));
        }
        return loginInfo;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UserLoginToken.class.isAssignableFrom(authentication);
    }

    private void wechatValidate(String openid, String loginToken) {
        String loginKey = CacheCode.WECHAT_LOGIN_TOKEN + openid;
        String cacheLoginToken = SystemUtil.redisCache().get(loginKey);
        if (cacheLoginToken == null || !cacheLoginToken.equals(loginToken))
            throw new ServiceException("wechatValidate 非法登录");
        SystemUtil.redisCache().delete(loginKey);
    }

    private void pwdValidate(String username, String rawPassword, String encodedPassword) {
        String userNameKey = CacheCode.PWD_ERR_CNT_KEY + username;
        RedisCache redisCache = SystemUtil.redisCache();
        Integer retryCount = redisCache.get(userNameKey);
        if (retryCount == null)
            retryCount = 0;
        if (retryCount >= maxRetryCount)
            throw new UserPasswordRetryLimitExceedException(maxRetryCount, lockTime);
        if (!SecurityUtils.matchesPassword(rawPassword, encodedPassword)) {
            retryCount = retryCount + 1;
            redisCache.set(userNameKey, retryCount, lockTime, TimeUnit.MINUTES);
            throw new UserPasswordNotMatchException();
        } else
            redisCache.delete(userNameKey);
    }

    public void smsValidate(SmsLoginBody smsLoginBody) {
        String number = smsLoginBody.getNumber();
        String code = smsLoginBody.getCode();
        String captcha = SystemUtil.redisCache().get(SMS_KEY + number);
        ServiceException.throwException(BeanUtils.isNull(captcha), "验证码已失效");
        ServiceException.throwException(!Objects.equals(code, captcha), "验证码错误");
    }
}
