package com.yunji.product.params;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ProductBindParam {

    @ApiModelProperty("商品ID")
    private Long productId;

}
