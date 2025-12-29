package com.yunji.common.model.dto;

import com.yunji.common.model.enums.LoginClientTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.common.core.domain.model
 * @Title: SmsLoginBody
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-21 17:17:13      V1.0        HuaAo       新建类
 */
@Data
public class SmsLoginBody implements ILoginCommonDTO {
    /**
     * 手机号/邮箱
     */
    @NotBlank(message = "手机号/邮箱不能为空")
    @ApiModelProperty("手机号/邮箱")
    private String number;
    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    @ApiModelProperty("验证码")
    private String code;

    @NotBlank(message = "用户类型不能为空")
    @ApiModelProperty("用户类型")
    private String userType;

    @ApiModelProperty(hidden = true)
    private LoginClientTypeEnum loginClient;
}