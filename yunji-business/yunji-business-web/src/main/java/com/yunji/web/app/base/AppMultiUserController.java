package com.yunji.web.app.base;

import com.yunji.base.business.MultiUserBusiness;
import com.yunji.base.business.UserLoginBusiness;
import com.yunji.base.dto.UserDTO;
import com.yunji.base.vo.UserInfoVO;
import com.yunji.common.annotation.Log;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.model.domain.SysUserDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.dto.WechatLoginBody;
import com.yunji.common.model.dto.WechatNoAuthBody;
import com.yunji.common.model.enums.LoginMethodTypeEnum;
import com.yunji.common.model.vo.LoginResponseVO;
import com.yunji.common.utils.ExcelUtil;
import com.yunji.system.context.SystemContext;
import com.yunji.system.service.TokenService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import static com.yunji.common.constant.General.TOKEN_PREFIX;

/**
 * @author : peter-zhu
 * @date : 2025/8/5 17:54
 * @description : TODO
 **/
@RestController
@Api(tags = "移动端-多用户管理")
@RequestMapping("/gateway/multiUser")
public class AppMultiUserController extends BaseController {
    @Resource
    private UserLoginBusiness business;

    @Resource
    private TokenService tokenService;

    @Resource
    MultiUserBusiness multiUserBusiness;

    @ApiOperation("获取登录用户类型")
    @GetMapping("/getUserTypes")
    public Response<List<String>> getUserTypes() {
        return ResponseHelper.success(business.getUserTypes(SystemContext.getUser().getUsername()));
    }

    @ApiOperation("多用户类型免登录切换")
    @GetMapping("/switchUserType/{userType}")
    public Response<LoginResponseVO> switchUserType(@PathVariable("userType") String userType) {
        LoginInfo user = SystemContext.getUser();
        WechatNoAuthBody wechat = new WechatNoAuthBody(true,
                new WechatLoginBody(userType, user.getUsername(), user.getOpenid(), user.getUnionid(), user.getLoginClient()));
        LoginInfo loginInfo = business.getAndValidate(wechat, LoginMethodTypeEnum.OPEN_ID);
        return ResponseHelper.success(new LoginResponseVO(loginInfo.getUserId(),
                loginInfo, TOKEN_PREFIX, tokenService.createToken(loginInfo)));
    }


    @GetMapping("/list")
    @ApiOperation("查询用户信息列表")
    public Response<List<SysUserDO>> list(SysUserDO user) {
        List<SysUserDO> list = multiUserBusiness.search(user);
        return ResponseHelper.successWithPage(list);
    }

    @PostMapping("/export")
    @ApiOperation("导出用户信息列表")
    @Log(title = "用户信息", businessType = BusinessType.EXPORT)
    public void export(SysUserDO user) {
        List<SysUserDO> list = multiUserBusiness.search(user);
        ExcelUtil<SysUserDO> util = new ExcelUtil<>(SysUserDO.class);
        util.exportExcel(response, list, "用户信息数据");
    }

    @GetMapping(value = "/{id}")
    @ApiOperation("获取用户信息详细")
    public Response<UserInfoVO> select(@PathVariable("id") Long id) {
        return ResponseHelper.success(multiUserBusiness.select(id));
    }

    @PostMapping
    @ApiOperation("创建用户信息")
    @Log(title = "用户信息", businessType = BusinessType.INSERT)
    //@PreAuthorize("@ss.hasPermi('system:subUser:add')")
    public Response<Long> create(@RequestBody UserDTO user) {
        return ResponseHelper.success(multiUserBusiness.create(user));
    }

    @PutMapping
    @ApiOperation("修改用户信息")
    //@PreAuthorize("@ss.hasPermi('system:subUser:edit')")
    @Log(title = "用户信息", businessType = BusinessType.UPDATE)
    public Response<String> update(@RequestBody UserDTO user) {
        multiUserBusiness.update(user);
        return ResponseHelper.success("编辑成功");
    }

    @DeleteMapping("/{ids}")
    @ApiOperation("删除用户信息")
    //@PreAuthorize("@ss.hasPermi('system:subUser:remove')")
    @Log(title = "用户信息", businessType = BusinessType.DELETE)
    public Response<String> remove(@PathVariable Long... ids) {
        multiUserBusiness.delete(ids);
        return ResponseHelper.success("删除成功");
    }
}
