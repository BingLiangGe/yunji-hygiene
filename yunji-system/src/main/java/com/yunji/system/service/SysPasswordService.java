package com.yunji.system.service;

import com.yunji.common.cache.RedisCache;
import com.yunji.common.constant.CacheCode;
import com.yunji.common.exception.user.UserPasswordNotMatchException;
import com.yunji.common.exception.user.UserPasswordRetryLimitExceedException;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.utils.SecurityUtils;
import com.yunji.system.context.AuthenticationContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 登录密码方法
 *
 * @author yunji
 */
@Component
public class SysPasswordService {
    @Autowired
    private RedisCache redisCache;

    @Value(value = "${user.password.maxRetryCount}")
    private int maxRetryCount;

    @Value(value = "${user.password.lockTime}")
    private int lockTime;

    /**
     * 登录账户密码错误次数缓存键名
     *
     * @param username 用户名
     * @return 缓存键key
     */
    private String getCacheKey(String username) {
        return CacheCode.PWD_ERR_CNT_KEY + username;
    }

    public void validate(SysUserDO user) {
        Authentication token = AuthenticationContextHolder.getContext();
        String username = token.getName();
        String password = token.getCredentials().toString();

        Integer retryCount = redisCache.get(getCacheKey(username));

        if (retryCount == null) {
            retryCount = 0;
        }

        if (retryCount >= Integer.valueOf(maxRetryCount).intValue()) {
            throw new UserPasswordRetryLimitExceedException(maxRetryCount, lockTime);
        }

        if (!matches(user, password)) {
            retryCount = retryCount + 1;
            redisCache.set(getCacheKey(username), retryCount, lockTime, TimeUnit.MINUTES);
            throw new UserPasswordNotMatchException();
        } else {
            clearLoginRecordCache(username);
        }
    }

    public boolean matches(SysUserDO user, String rawPassword) {
        return SecurityUtils.matchesPassword(rawPassword, user.getPassword());
    }

    public void clearLoginRecordCache(String loginName) {
        if (redisCache.hasKey(getCacheKey(loginName))) {
            redisCache.delete(getCacheKey(loginName));
        }
    }
}
