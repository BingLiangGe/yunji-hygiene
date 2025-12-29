package com.yunji.common.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.dto
 * @Title: MemberFeedbackDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-30 10:09:46      V1.0        HuaAo       新建类
 */
@Data
public class MemberFeedbackDTO {

    @NotNull(message = "二维码不能为空")
    @ApiModelProperty(value = "货柜二维码", required = true)
    private String qrcode;

    @NotNull(message = "故障问题不能为空")
    @ApiModelProperty(value = "故障问题", required = true)
    private String content;

    @ApiModelProperty("照片")
    private String albumPics;

}