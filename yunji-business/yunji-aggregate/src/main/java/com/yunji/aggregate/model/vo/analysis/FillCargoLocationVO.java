package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FillCargoLocationVO {

    @ApiModelProperty("点位ID")
    private Long locationId;

    @ApiModelProperty("点位名称")
    private String locationName;

    @ApiModelProperty("网点名称")
    private String siteName;

    @ApiModelProperty("详细地址")
    private String address;

    @ApiModelProperty("可补商品")
    private Integer fillCargoProduct;

    @ApiModelProperty("可补货柜")
    private Integer fillCargoContainer;

}
