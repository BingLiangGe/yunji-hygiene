package com.yunji.order.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderVisualDetailDTO implements Serializable {
    private static final long serialVersionUID = -9999;

    @ApiModelProperty("订单Code")
    private String orderCode;
    @ApiModelProperty("商品ID")
    private Long productId;     // 商品ID
    @ApiModelProperty("商品SKU")
    private String sku;
    @ApiModelProperty("商品名称")
    private String productName;     // 商品名称
    @ApiModelProperty("商品数量")
    private Integer productNums;    // 商品数量
    @ApiModelProperty("应收金额")
    private BigDecimal payableAmount;
    @ApiModelProperty("应收单价金额")
    private BigDecimal payableUnitAmount;
}
