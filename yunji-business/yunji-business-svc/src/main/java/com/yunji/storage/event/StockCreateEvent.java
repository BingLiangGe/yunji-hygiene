package com.yunji.storage.event;

import com.yunji.common.annotation.Excel;
import com.yunji.storage.dto.StockDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class StockCreateEvent {

    @ApiModelProperty("业务单ID")
    private Long businessId;
    @ApiModelProperty("业务单号")
    private String businessCode;
    @ApiModelProperty("单据状态 1-待出入库 2-已出入库 3-部分出入库 4-已取消")
    @Excel(name = "单据状态 1-待出入库 2-已出入库 3-部分出入库 4-已取消", width = 15)
    private Integer storageStatus;
    @ApiModelProperty("单据类型 1-入库 2-出库")
    @Excel(name = "单据类型 1-入库 2-出库", width = 15)
    private Integer storageType;
    @ApiModelProperty("所属单位ID")
    private Long belongId;
    List<StockDTO> detailList;

    public StockCreateEvent(Long belongId, String businessCode, Long businessId, List<StockDTO> detailList) {
        this.belongId = belongId;
        this.businessCode = businessCode;
        this.businessId = businessId;
        this.detailList = detailList;
    }

    public StockCreateEvent(Long businessId, String businessCode, Integer storageStatus, Integer storageType, Long belongId, List<StockDTO> detailList) {
        this.businessId = businessId;
        this.businessCode = businessCode;
        this.storageStatus = storageStatus;
        this.storageType = storageType;
        this.belongId = belongId;
        this.detailList = detailList;
    }
}
