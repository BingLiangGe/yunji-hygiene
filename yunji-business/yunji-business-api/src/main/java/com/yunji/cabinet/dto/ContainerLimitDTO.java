package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ContainerLimitDTO {

    private Long productId;
    private String typeCode;
    private Integer ceilingQuantity;
    @ApiModelProperty("是否应用")
    private boolean isApply;

}
