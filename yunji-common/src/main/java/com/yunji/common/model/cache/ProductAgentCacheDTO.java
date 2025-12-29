package com.yunji.common.model.cache;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductAgentCacheDTO {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "用户类型 11-代理 13-网点")
    private String userType;

    @ApiModelProperty(value = "所属ID")
    private Long belongId;

    @ApiModelProperty(value = "代理商ID")
    private Long agentId;

    @ApiModelProperty(value = "经理用户ID")
    private Long managerId;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "销售价格")
    private BigDecimal price;

    @ApiModelProperty(value = "成本价格")
    private BigDecimal costPrice;

    @ApiModelProperty(value = "折扣价格")
    private BigDecimal discountPrice;

    @ApiModelProperty(value = "代理定价")
    private BigDecimal agentPrice;

    @ApiModelProperty(value = "网点定价")
    private BigDecimal managerPrice;

    @ApiModelProperty(value = "单笔分润金额")
    private BigDecimal eachAmount;

    @ApiModelProperty(value = "授权状态(0:正常;1:停用)")
    private Integer status;

    @ApiModelProperty(value = "指定状态(0:全部:1:指定)")
    private Integer appointStatus;

    @ApiModelProperty(value = "网点授权状态(0:授权;1:未授权)")
    private Integer accreditStatus;

    @ApiModelProperty(value = "修改状态(0:未修改;1:已修改)")
    private Integer changeStatus;

    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "代理商名称")
    private String agentName;

}
