package com.yunji.base.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SiteLocationVO {

    @ApiModelProperty("点位ID")
    private Long locationId;

    @ApiModelProperty(value = "点位名称")
    private String locationName;

    @ApiModelProperty(value = "点位类型ID")
    private Long locationTypeId;

    @ApiModelProperty(value = "点位类型名称")
    private String locationTypeName;

    @ApiModelProperty(value = "省份名称")
    private String provinceName;

    @ApiModelProperty(value = "城市名称")
    private String cityName;

    @ApiModelProperty(value = "区县名称")
    private String countyName;

    @ApiModelProperty(value = "省份代码")
    private String provinceCode;

    @ApiModelProperty(value = "城市代码")
    private String cityCode;

    @ApiModelProperty(value = "区县代码")
    private String countyCode;

    @ApiModelProperty(value = "详细地址")
    private String address;

    @ApiModelProperty(value = "网点ID")
    private Long siteId;

    @ApiModelProperty("网点名称")
    private String siteName;

    @ApiModelProperty("货柜数量")
    private Integer containerNums;
}
