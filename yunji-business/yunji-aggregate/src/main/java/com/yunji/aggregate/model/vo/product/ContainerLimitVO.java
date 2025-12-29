package com.yunji.aggregate.model.vo.product;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ContainerLimitVO {

    @ApiModelProperty("商品ID")
    private Long productId;
    @ApiModelProperty("货柜类型")
    private String typeCode;
    @ApiModelProperty("容量上限")
    private Integer ceilingQuantity;
}
