package com.yunji.storage.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.dto
 * @Title: RepairAuditDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-29 10:32:33      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairAuditDTO {

    @ApiModelProperty(value = "坏返ID", required = true)
    private Long repairId;

    @ApiModelProperty(value = "审核状态 1-通过 2-驳回", required = true)
    private Integer auditStatus;

    @ApiModelProperty(value = "处理类型 1-坏返 2-报废", required = true)
    private Integer handleType;

    @ApiModelProperty("驳回原因")
    private String reason;

    @ApiModelProperty(value = "入库单位", required = true)
    private Long intoBelongId;

}