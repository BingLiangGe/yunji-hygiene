package com.yunji.order.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.order.dto
 * @Title: RefundDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-31 14:25:03      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AppRefundCreateDTO extends RefundCreateDTO {

    @ApiModelProperty("问题描述 这个存快照")
    @NotNull(message = "问题描述不能为空")
    private String issue;

    @ApiModelProperty("问题图片数组 逗号隔开")
    @NotEmpty(message = "问题图片数组不能为空")
    private String issuePics;
}