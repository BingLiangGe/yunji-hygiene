package com.yunji.aggregate.model.dto.analysis;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.order.params
 * @Title: OrderCountParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-20 15:24:21      V1.0        HuaAo       新建类
 */

public class PayoutCountParam {

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("申请状态")
    private Integer applyStatus;

    public Long getBelongId() {
        return belongId;
    }

    public void setBelongId(Long belongId) {
        this.belongId = belongId;
    }

    public Integer getApplyStatus() {
        return applyStatus;
    }

    public void setApplyStatus(Integer applyStatus) {
        this.applyStatus = applyStatus;
    }
}