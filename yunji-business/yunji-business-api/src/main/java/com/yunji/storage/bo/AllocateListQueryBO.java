package com.yunji.storage.bo;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AllocateListQueryBO {

    @ApiModelProperty("所属单位ID")
    private Long belongId;

    @ApiModelProperty("调拨状态 0-草稿 1-待出库 2-待收货 3-已完成 4-已取消 5-作废")
    @Excel(name = "调拨状态 0-草稿 1-待出库 2-待收货 3-已完成 4-已取消 5-作废", width = 15)
    private Integer allocateStatus;

    public AllocateListQueryBO(Long belongId, Integer allocateStatus) {
        this.allocateStatus = allocateStatus;
        this.belongId = belongId;
    }
}
