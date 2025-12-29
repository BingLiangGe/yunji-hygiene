package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScanUserStatsVO {
    @ApiModelProperty("总扫码用户数")
    private Integer totalScanUserNum;
    @ApiModelProperty("下单用户数")
    private Integer orderUserNum;
    @ApiModelProperty("付款用户数")
    private Integer payUserNum;

    @ApiModelProperty("下单用户转化率// 下单/扫码 *100")
    private Double orderRatePercent;
    @ApiModelProperty("付示用户转化率 付款/下单 *100")
    private Double payRateFromOrderPercent;

}
