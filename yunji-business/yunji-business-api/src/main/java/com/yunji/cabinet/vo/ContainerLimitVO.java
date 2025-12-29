package com.yunji.cabinet.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ContainerLimitVO {

    @ApiModelProperty("商品ID")
    private Long productId;
    @ApiModelProperty("商品名称")
    private String productName;
    @ApiModelProperty("货柜类型")
    private String typeCode;
    @ApiModelProperty("容量上限")
    private Integer ceilingQuantity;

}
