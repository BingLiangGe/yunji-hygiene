package com.yunji.web.pc.base;


import com.yunji.base.business.UserLoginBusiness;
import com.yunji.common.annotation.Anonymous;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.model.domain.MemberDO;
import com.yunji.common.model.dto.AuthWechatDTO;
import com.yunji.common.model.dto.LoginBody;
import com.yunji.common.model.dto.WechatLoginBody;
import com.yunji.common.model.enums.LoginClientTypeEnum;
import com.yunji.common.model.vo.LoginResponseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author : peter-zhu
 * @date : 2025/8/4 16:25
 * @description : TODO
 */
@Api(tags = "管理端-登录模块")
@RestController
@RequestMapping("/gateway/home")
@Anonymous
public class AppLoginController extends BaseController {
    @Resource
    private UserLoginBusiness business;

    @ApiOperation("微信授权登录并返回登录token和用户类型以及手机号")
    @PostMapping("/authByWechat")
    public Response<Map<String, Object>> authByWechat(@RequestBody @Valid AuthWechatDTO wechat) {
        return ResponseHelper.success(business.authByWechat(wechat));
    }

    @ApiOperation("APP微信登录(网点 代理 员工 客户)")
    @PostMapping("/loginByWechat")
    public Response<LoginResponseVO> loginByWechat(@RequestBody @Valid WechatLoginBody wechat) {
        wechat.setLoginClient(wechat.getLoginToken().startsWith(LoginClientTypeEnum.SYSTEM_APP.name())
                ? LoginClientTypeEnum.SYSTEM_APP : LoginClientTypeEnum.CUSTOMER_APP);
        return ResponseHelper.success(business.loginByWechat(wechat));
    }

    @ApiOperation("APP账户密码登录")
    @PostMapping("/loginByPwd")
    public Response<LoginResponseVO> loginByPwd(@RequestBody @Valid LoginBody loginBody) {
        loginBody.setLoginClient(LoginClientTypeEnum.SYSTEM_APP);
        return ResponseHelper.success(business.loginByPwd(loginBody));
    }

    @ApiOperation("用户端获取用户信息")
    @GetMapping("/getUser")
    public Response<MemberDO> getWechatUser() {
        return ResponseHelper.success(business.getWechatUser());
    }

    @ApiOperation("获取登录用户类型")
    @GetMapping("/getUserTypes/{phone}")
    public Response<List<String>> getUserTypes(@PathVariable String phone) {
        return ResponseHelper.success(business.getUserTypes(phone));
    }
}
