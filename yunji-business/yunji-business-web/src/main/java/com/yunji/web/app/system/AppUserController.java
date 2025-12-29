package com.yunji.web.app.system;

import com.yunji.base.cache.BaseCache;
import com.yunji.common.annotation.Log;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.SecurityUtils;
import com.yunji.common.utils.StringUtils;
import com.yunji.system.context.SystemContext;
import com.yunji.system.service.ISysUserService;
import com.yunji.system.service.TokenService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "移动端-用户管理")
@RestController
@RequestMapping("/gateway/user")
public class AppUserController {

    @Autowired
    private ISysUserService userService;

    @Autowired
    private TokenService tokenService;

    @ApiOperation("修改密码")
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    //@PreAuthorize("@ss.hasPermi('system:subUser:resetPwd')")
    public Response<String> updatePwd(String oldPassword, String newPassword) {
        LoginInfo loginUser = SystemContext.getUser();
        String userName = loginUser.getUsername();
        String password = loginUser.getPassword();
        if (!SecurityUtils.matchesPassword(oldPassword, password)) {
            return ResponseHelper.failure("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, password)) {
            return ResponseHelper.failure("新密码不能与旧密码相同");
        }
        newPassword = SecurityUtils.encryptPassword(newPassword);
        if (userService.resetUserPwd(userName, newPassword) > 0) {
            // 更新缓存用户密码
            // loginUser.getUser().setPassword(newPassword);
            tokenService.setLoginUser(loginUser);
            return ResponseHelper.success();
        }
        return ResponseHelper.failure("修改密码异常，请联系管理员");
    }

    /**
     * 修改用户
     */
    @ApiOperation("修改用户")
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public Response<String> updateProfile(@RequestBody SysUserDO user) {
        LoginInfo loginUser = SystemContext.getUser();
        SysUserDO currentUser = BaseCache.getUser(loginUser.getUserId());
        currentUser.setNickName(user.getNickName());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhonenumber(user.getPhonenumber());
        currentUser.setUserName(user.getPhonenumber());
        currentUser.setSex(user.getSex());
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(currentUser)) {
            return ResponseHelper.failure("修改用户'" + loginUser.getUsername() + "'失败，手机号码已存在");
        }
        if (StringUtils.isNotEmpty(user.getUserName()) && !userService.checkUserNameUnique(currentUser)) {
            return ResponseHelper.failure("修改用户'" + loginUser.getUsername() + "'失败，账号");
        }
        if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(currentUser)) {
            return ResponseHelper.failure("修改用户'" + loginUser.getUsername() + "'失败，邮箱账号已存在");
        }
        if (userService.updateUserProfile(currentUser) > 0) {
            // 更新缓存用户信息
            tokenService.setLoginUser(loginUser);
            return ResponseHelper.success();
        }
        return ResponseHelper.failure("修改个人信息异常，请联系管理员");
    }

}
