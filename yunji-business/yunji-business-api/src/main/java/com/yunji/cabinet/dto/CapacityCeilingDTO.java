package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CapacityCeilingDTO {

    @ApiModelProperty("货柜类型")
    private String typeCode;

    @ApiModelProperty("商品ID")
    private Long productId;

}
