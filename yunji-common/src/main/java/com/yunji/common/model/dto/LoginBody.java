package com.yunji.common.model.dto;

import com.yunji.common.model.enums.LoginClientTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 用户登录对象
 *
 * @author yunji
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginBody implements ILoginCommonDTO {
    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @ApiModelProperty("用户名")
    private String username;

    /**
     * 用户密码
     */
    @NotBlank(message = "用户密码不能为空")
    @ApiModelProperty("用户密码")
    private String password;

    /**
     * 验证码
     */
    @ApiModelProperty("验证码")
    private String code;

    /**
     * 唯一标识
     */
    @ApiModelProperty("唯一标识")
    private String uuid;

    @NotBlank(message = "用户类型不能为空")
    @ApiModelProperty("用户类型")
    private String userType;

    @ApiModelProperty(hidden = true)
    private LoginClientTypeEnum loginClient;
}
