package com.yunji.web.pc.system;

import com.google.common.collect.Maps;
import com.yunji.base.business.UserLoginBusiness;
import com.yunji.base.cache.BaseCache;
import com.yunji.common.annotation.Anonymous;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.model.domain.SysMenuDO;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginBody;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.dto.SmsLoginBody;
import com.yunji.common.model.enums.LoginClientTypeEnum;
import com.yunji.common.model.vo.LoginResponseVO;
import com.yunji.common.model.vo.RouterVo;
import com.yunji.common.utils.SecurityUtils;
import com.yunji.system.service.ISysMenuService;
import com.yunji.system.service.SysLoginService;
import com.yunji.system.service.SysPermissionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 登录验证
 *
 * @author ruoyi
 */
@Api(tags = "登陆验证")
@RestController
@Anonymous
public class SysLoginController {
    @Autowired
    private SysLoginService loginService;

    @Resource
    private UserLoginBusiness business;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    @ApiOperation("获取登录用户类型")
    @GetMapping("/getUserTypes/{phone}")
    public Response<List<String>> getUserTypes(@PathVariable String phone) {
        return ResponseHelper.success(business.getUserTypes(phone));
    }

    @ApiOperation("登陆方法")
    @PostMapping("/login")
    public Response<LoginResponseVO> login(@RequestBody @Valid LoginBody loginBody) {
        loginBody.setLoginClient(LoginClientTypeEnum.SYSTEM_PC);
        return ResponseHelper.success(loginService.loginByPwd(loginBody));
    }

    @ApiOperation("短信登录")
    @PostMapping("/smsLogin")
    public Response<LoginResponseVO> smsLogin(@RequestBody @Valid SmsLoginBody smsLoginBody) {
        smsLoginBody.setLoginClient(LoginClientTypeEnum.SYSTEM_PC);
        return ResponseHelper.success(loginService.smsLogin(smsLoginBody));
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @ApiOperation("获取用户信息")
    @GetMapping("getInfo")
    public Response<Map<String, Object>> getInfo() {
        LoginInfo info = SecurityUtils.getLoginUser();
        SysUserDO user = BaseCache.getUser(info.getUserId());
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        Map<String, Object> map = Maps.newHashMap();
        map.put("user", user);
        map.put("roles", roles);
        map.put("permissions", permissions);
        return ResponseHelper.success(map);
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @ApiOperation("获取路由信息")
    @GetMapping("getRouters")
    public Response<List<RouterVo>> getRouters() {
        Long userId = SecurityUtils.getUserId();
        List<SysMenuDO> menus = menuService.selectMenuTreeByUserId(userId);
        return ResponseHelper.success(menuService.buildMenus(menus));
    }

    @Anonymous
    @ApiOperation("获取某个用户token")
    @GetMapping("/getToken")
    public Response<Boolean> getToken() {
        return ResponseHelper.success();
    }
}
