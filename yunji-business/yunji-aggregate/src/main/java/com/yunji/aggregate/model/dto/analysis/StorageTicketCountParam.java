package com.yunji.aggregate.model.dto.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.params
 * @Title: StorageTicketCountParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 11:17:05      V1.0        HuaAo       新建类
 */
@Data
public class StorageTicketCountParam {

    @ApiModelProperty("业务类型 0-无 1-调拨单 2-坏返单 3-维修单 4-盘点单 5-生产单 6-采购单 7-退货单 8-废品单 9-其他  ")
    private Integer businessType;

    @ApiModelProperty("出入库类型 1-入库 2-出库")
    private Integer storageType;

    @ApiModelProperty("出入库状态 1-待出入库 2-已出入库 3-部分出入库 4-已取消")
    private Integer storageStatus;

    @ApiModelProperty("操作状态 0-无操作 1-已上传物流 2-已上传附件")
    private Integer operateStatus;

    @ApiModelProperty("所属单位")
    private Long belongId;

}