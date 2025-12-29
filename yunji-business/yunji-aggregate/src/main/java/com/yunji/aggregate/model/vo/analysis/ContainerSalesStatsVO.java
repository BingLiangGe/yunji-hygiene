package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ContainerSalesStatsVO {

    private Long containerId;
    @ApiModelProperty("货柜Imei")
    private String chipImei;
    @ApiModelProperty("货柜二维码")
    private String qrcode;
    @ApiModelProperty("货柜名称")
    private String containerName;
    private Long agentId;
    @ApiModelProperty("代理商名称")
    private String agentName;
    private Long siteId;
    @ApiModelProperty("网点名称")
    private String siteName;
    private Long locationId;
    @ApiModelProperty("点位名称")
    private String locationName;
    private Long locationTypeId;
    @ApiModelProperty("点位类型名称")
    private String locationTypeName;
    @ApiModelProperty("订单量")
    private Integer orderNums;
    @ApiModelProperty("商品销量")
    private Integer salesVolume;
    @ApiModelProperty("销售金额")
    private BigDecimal salesAmount;
}
