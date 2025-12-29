package com.yunji.system.handle;

import com.alibaba.fastjson2.JSON;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.constant.General;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.MessageUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.common.utils.http.ServletUtils;
import com.yunji.system.manager.AsyncFactory;
import com.yunji.system.manager.AsyncManager;
import com.yunji.system.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 * 自定义退出处理类 返回成功
 *
 * @author yunji
 */
@Configuration
public class LogoutSuccessHandlerImpl implements LogoutSuccessHandler {
    @Autowired
    private TokenService tokenService;

    /**
     * 退出处理
     *
     * @return
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        LoginInfo loginUser = tokenService.getLoginUser();
        if (BeanUtils.isNotNull(loginUser)) {
            String userName = loginUser.getUsername();
            // 删除用户缓存记录
            tokenService.delLoginUser(loginUser.getTokenKey());
            // 记录用户退出日志
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(userName, General.LOGOUT, MessageUtils.message("user.logout.success")));
        }
        ServletUtils.renderString(response, JSON.toJSONString(ResponseHelper.success(MessageUtils.message("user.logout.success"))));
    }
}
