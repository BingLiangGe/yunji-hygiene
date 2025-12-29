package com.yunji.base.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SiteLocationTypeVO {

    @ApiModelProperty("网点类型ID")
    private Long locationTypeId;

    @ApiModelProperty("网点类型名称")
    private String locationTypeName;

}
