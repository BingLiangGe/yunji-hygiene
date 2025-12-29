package com.yunji.base.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class SiteLocationTypeDTO {

    @ApiModelProperty("点位类型ID")
    private Long locationTypeId;

    @ApiModelProperty(value = "点位类型名称", required = true)
    @NotNull(message = "点位类型名称不能为空")
    private String locationTypeName;
}
