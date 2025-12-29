package com.yunji.aggregate.model.dto.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.order.params
 * @Title: RefundCountParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 09:38:49      V1.0        HuaAo       新建类
 */
@Data
public class RefundCountParam {

    @ApiModelProperty("申请人ID")
    private Long userId;

    @ApiModelProperty("申请状态 1-待审核 2-待退款 3-已驳回 4-退款成功 5-退款失败 6-已关闭")
    private Integer applyStatus;

    @ApiModelProperty("审核人ID")
    private Long auditId;
}