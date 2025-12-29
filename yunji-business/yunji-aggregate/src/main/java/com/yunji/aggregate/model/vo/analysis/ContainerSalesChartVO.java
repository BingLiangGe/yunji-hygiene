package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ContainerSalesChartVO {

    @ApiModelProperty("货柜名称")
    private String containerName;
    @ApiModelProperty("商品销量")
    private Integer salesVolume;
    @ApiModelProperty("销售金额")
    private BigDecimal salesAmount;

}
