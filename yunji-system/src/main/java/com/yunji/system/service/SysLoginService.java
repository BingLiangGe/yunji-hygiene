package com.yunji.system.service;

import com.yunji.common.cache.RedisCache;
import com.yunji.common.constant.CacheCode;
import com.yunji.common.constant.General;
import com.yunji.common.constant.UserCode;
import com.yunji.common.exception.user.BlackListException;
import com.yunji.common.exception.user.CaptchaException;
import com.yunji.common.exception.user.CaptchaExpireException;
import com.yunji.common.exception.user.UserPasswordNotMatchException;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginBody;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.dto.SmsLoginBody;
import com.yunji.common.model.enums.LoginClientTypeEnum;
import com.yunji.common.model.enums.LoginMethodTypeEnum;
import com.yunji.common.model.vo.LoginResponseVO;
import com.yunji.common.utils.MessageUtils;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.common.utils.ip.IpUtils;
import com.yunji.system.context.AuthenticationContextHolder;
import com.yunji.system.manager.AsyncFactory;
import com.yunji.system.manager.AsyncManager;
import com.yunji.system.provide.UserLoginToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.yunji.common.constant.General.TOKEN_PREFIX;

/**
 * 登录校验方法
 *
 * @author yunji
 */
@Component
public class SysLoginService {
    @Autowired
    private TokenService tokenService;

    @Resource
    private AuthenticationManager authenticationManager;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    public LoginInfo getAndValidate(Object login, LoginMethodTypeEnum type) {
        LoginInfo loginInfo;
        try {
            UserLoginToken userLoginToken = new UserLoginToken(login, type);
            AuthenticationContextHolder.setContext(userLoginToken);
            Authentication authentication = authenticationManager.authenticate(userLoginToken);
            loginInfo = (LoginInfo) authentication.getPrincipal();
        } finally {
            AuthenticationContextHolder.clearContext();
        }
        return loginInfo;
    }

    public LoginResponseVO loginByPwd(LoginBody loginBody) {
        String username = loginBody.getUsername();
        // 验证码校验
        if (LoginClientTypeEnum.SYSTEM_PC.equals(loginBody.getLoginClient()))
            validateCaptcha(username, loginBody.getCode(), loginBody.getUuid());
        // 登录前置校验
        loginPreCheck(username, loginBody.getPassword());
        LoginInfo loginInfo = getAndValidate(loginBody, LoginMethodTypeEnum.PWD);
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, General.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        recordLoginInfo(loginInfo.getUserId());
        return new LoginResponseVO(loginInfo.getUserId(), loginInfo, TOKEN_PREFIX,
                tokenService.createToken(loginInfo));
    }

    public LoginResponseVO smsLogin(SmsLoginBody smsLoginBody) {
        LoginInfo loginInfo = getAndValidate(smsLoginBody, LoginMethodTypeEnum.SMS);
        recordLoginInfo(loginInfo.getUserId());
        return new LoginResponseVO(loginInfo.getUserId(), loginInfo, TOKEN_PREFIX,
                tokenService.createToken(loginInfo));
    }

    /**
     * 校验验证码
     *
     * @param username 用户名
     * @param code     验证码
     * @param uuid     唯一标识
     * @return 结果
     */
    public void validateCaptcha(String username, String code, String uuid) {
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled) {
            String verifyKey = CacheCode.CAPTCHA_CODE_KEY + BeanUtils.getString(uuid);
            String captcha = redisCache.get(verifyKey);
            redisCache.delete(verifyKey);
            if (captcha == null) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, General.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                throw new CaptchaExpireException();
            }
            if (!code.equalsIgnoreCase(captcha)) {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, General.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                throw new CaptchaException();
            }
        }
    }

    /**
     * 登录前置校验
     *
     * @param username 用户名
     * @param password 用户密码
     */
    public void loginPreCheck(String username, String password) {
        // 密码如果不在指定范围内 错误
        if (password.length() < UserCode.PASSWORD_MIN_LENGTH || password.length() > UserCode.PASSWORD_MAX_LENGTH) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, General.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // 用户名不在指定范围内 错误
        if (username.length() < UserCode.USERNAME_MIN_LENGTH || username.length() > UserCode.USERNAME_MAX_LENGTH) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, General.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // IP黑名单校验
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr())) {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, General.LOGIN_FAIL, MessageUtils.message("login.blocked")));
            throw new BlackListException();
        }
    }

    /**
     * 记录登录信息
     */
    public void recordLoginInfo(Long userId) {
        SysUserDO sysUser = new SysUserDO();
        sysUser.setUserId(userId);
        sysUser.setLoginIp(IpUtils.getIpAddr());
        sysUser.setLoginDate(TimeUtils.getNowDate());
        userService.updateUserProfile(sysUser);
    }
}
