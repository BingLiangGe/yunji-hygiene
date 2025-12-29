package com.yunji.storage.bo;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DiscardSelectQueryBO {

    @ApiModelProperty("报废单据单号")
    @Excel(name = "报废单据单号", width = 15)
    private String discardCode;

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("报废状态")
    private Integer discardStatus;

    public DiscardSelectQueryBO(Long belongId, Integer discardStatus) {
        this.belongId = belongId;
        this.discardStatus = discardStatus;
    }

    public DiscardSelectQueryBO(String discardCode) {
        this.discardCode = discardCode;
    }
}
