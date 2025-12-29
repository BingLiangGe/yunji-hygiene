package com.yunji.storage.bo;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class StockTakeResetBO {

    private Long stockTakeId;

    @ApiModelProperty("审核人ID")
    private Long auditId;

    @ApiModelProperty("审核人所属ID")
    private Long auditBelongId;

    @ApiModelProperty("审核人姓名")
    @Excel(name = "审核人姓名", width = 15)
    private String auditName;

    @ApiModelProperty("审核人所属名称")
    @Excel(name = "审核人所属名称", width = 15)
    private String auditBelongName;

    @ApiModelProperty("审核时间")
    @Excel(name = "审核时间", width = 15)
    private Date auditTime;

    @ApiModelProperty("审核状态 0-待审核 1-通过 2-驳回")
    @Excel(name = "审核状态 0-待审核 1-通过 2-驳回", width = 15)
    private Integer auditStatus;
}
