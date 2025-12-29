package com.yunji.product.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ProductCompareVO {

    @ApiModelProperty("商品ID")
    private Long id;

    @ApiModelProperty("商品类型")
    private Integer productType;

    @ApiModelProperty("商品名称")
    private String productName;

    @ApiModelProperty("旧代理授权")
    private Integer oldStatus;

    @ApiModelProperty("新代理授权")
    private Integer newStatus;

}
