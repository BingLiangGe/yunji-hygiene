package com.yunji.storage.bo;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DiscardRemoveBO {

    @ApiModelProperty("所属单位ID")
    private Long belongId;

    @ApiModelProperty("报废状态 报废状态 0-草稿 1-已提交 2-已完成 3-已取消 4-作废")
    @Excel(name = "报废状态 报废状态 0-草稿 1-已提交 2-已完成 3-已取消 4-作废", width = 15)
    private Integer discardStatus;

    public DiscardRemoveBO(Long belongId, Integer discardStatus) {
        this.belongId = belongId;
        this.discardStatus = discardStatus;
    }
}
