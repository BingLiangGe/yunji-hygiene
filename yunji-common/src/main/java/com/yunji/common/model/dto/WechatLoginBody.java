package com.yunji.common.model.dto;

import com.yunji.common.model.enums.LoginClientTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class WechatLoginBody implements ILoginCommonDTO {
    @NotBlank(message = "手机号不能为空")
    @ApiModelProperty("手机号")
    private String phone;
    @NotBlank(message = "用户类型不能为空")
    @ApiModelProperty("用户类型")
    private String userType;
    @NotBlank(message = "openid不能为空")
    @ApiModelProperty("openid")
    private String openid;
    @NotBlank(message = "loginToken不能为空")
    @ApiModelProperty("loginToken")
    private String loginToken;
    @NotBlank(message = "unionid不能为空")
    @ApiModelProperty("unionid")
    private String unionid;
    @ApiModelProperty(hidden = true)
    private LoginClientTypeEnum loginClient;

    public WechatLoginBody() {
    }

    public WechatLoginBody(String userType, String phone, String openid, String unionid, LoginClientTypeEnum loginClient) {
        this.openid = openid;
        this.phone = phone;
        this.unionid = unionid;
        this.userType = userType;
        this.loginClient = loginClient;
    }
}
