package com.yunji.storage.params;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.params
 * @Title: RepairCountParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 10:18:01      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairCountParam {

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("维修状态 0-草稿 1-已提交 2-待入库 3-已完成 4-已取消 5-作废")
    private Integer repairStatus;

    @ApiModelProperty("审核状态 0-待审核 1-通过 2-驳回")
    private Integer auditStatus;

    @ApiModelProperty("处理类型 1-返厂 2-报废")
    private Integer handleType;

    public Long getBelongId() {
        return belongId;
    }

    public void setBelongId(Long belongId) {
        this.belongId = belongId;
    }

    public Integer getRepairStatus() {
        return repairStatus;
    }

    public void setRepairStatus(Integer repairStatus) {
        this.repairStatus = repairStatus;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Integer getHandleType() {
        return handleType;
    }

    public void setHandleType(Integer handleType) {
        this.handleType = handleType;
    }
}