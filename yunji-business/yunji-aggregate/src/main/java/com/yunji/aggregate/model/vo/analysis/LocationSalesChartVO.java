package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LocationSalesChartVO {

    @ApiModelProperty("点位名称")
    private String locationName;
    @ApiModelProperty("商品销量")
    private Integer salesVolume;
    @ApiModelProperty("销售金额")
    private BigDecimal salesAmount;
    @ApiModelProperty("订单数量")
    private Integer orderNums;

}
