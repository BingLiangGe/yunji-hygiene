package com.yunji.order.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/3/28 09:36
 * @description : TODO
 **/
@Data
public class RefundDetailVO {
    private Long refundDetailId;
    private Long refundId;
    @ApiModelProperty("sku")
    private String sku;
    @ApiModelProperty("商品名称")
    private String productName;
    @ApiModelProperty("商品类型名称")
    private String productTypeName;
    @ApiModelProperty("商品图片")
    private String albumPics;
    @ApiModelProperty("订单明细数量")
    private Integer productNums;
    @ApiModelProperty("订单明细退款数量")
    private Integer refundNums;

    @ApiModelProperty("原销售价")
    private BigDecimal price;
    @ApiModelProperty("原销售单价")
    private BigDecimal unitPrice;
    @ApiModelProperty("成本总价")
    private BigDecimal costPrice;
    @ApiModelProperty("成本单价")
    private BigDecimal costUnitPrice;
    @ApiModelProperty("网点销售总价")
    private BigDecimal siteSalePrice;
    @ApiModelProperty("网点销售单价")
    private BigDecimal unitSalePrice;
    @ApiModelProperty("应收金额")
    private BigDecimal payableAmount;
    @ApiModelProperty("应收单价金额")
    private BigDecimal payableUnitAmount;
}