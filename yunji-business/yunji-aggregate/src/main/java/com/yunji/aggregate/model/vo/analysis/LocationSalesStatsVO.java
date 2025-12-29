package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LocationSalesStatsVO {

    @ApiModelProperty("点位ID")
    private Long locationId;
    @ApiModelProperty("点位名称")
    private String locationName;
    private Long locationTypeId;
    @ApiModelProperty("点位类型")
    private String locationTypeName;
    private Long agentId;
    @ApiModelProperty("代理商名称")
    private String agentName;
    private Long siteId;
    @ApiModelProperty("网点名称")
    private String siteName;
    @ApiModelProperty("员工数")
    private Integer staffNums;
    @ApiModelProperty("货柜数")
    private Integer containerNums;
    @ApiModelProperty("订单量")
    private Integer orderNums;
    @ApiModelProperty("商品销量")
    private Integer salesVolume;
    @ApiModelProperty("销售金额")
    private BigDecimal salesAmount;

}
