package com.yunji.system.provide;

import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.enums.LoginMethodTypeEnum;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;

/**
 * @author : peter-zhu
 * @date : 2025/7/31 13:46
 * @description : TODO
 **/
public class UserLoginToken extends AbstractAuthenticationToken {
    private LoginInfo principal;  // 用户
    private final Object credentials;      // 密码
    @Getter
    private final LoginMethodTypeEnum loginMethodType;         // 用户类型

    // 未认证构造器
    public UserLoginToken(Object credentials, LoginMethodTypeEnum loginMethodType) {
        super(null);
        this.credentials = credentials;
        this.loginMethodType = loginMethodType;
        super.setAuthenticated(false);
    }

    // 认证后构造器
    public UserLoginToken(LoginInfo principal) {
        super(null);
        this.principal = principal;
        this.credentials = null;
        this.loginMethodType = null;
        super.setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return credentials;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }
}
