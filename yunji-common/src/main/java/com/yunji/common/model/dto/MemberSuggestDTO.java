package com.yunji.common.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.dto
 * @Title: MemberSuggestDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-30 18:20:40      V1.0        HuaAo       新建类
 */
@Data
public class MemberSuggestDTO {

    @ApiModelProperty(name = "建议内容", required = true)
    private String content;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户类型")
    private String userType;

    @ApiModelProperty("用户名称")
    private String userName;

    @ApiModelProperty("手机号")
    private String phoneNumber;

}