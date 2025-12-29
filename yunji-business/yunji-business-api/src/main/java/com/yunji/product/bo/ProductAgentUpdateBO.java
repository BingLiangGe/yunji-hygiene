package com.yunji.product.bo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProductAgentUpdateBO {

    private Long productId;

    private Long agentId;

    private Long belongId;

    private Long managerId;

    private String userType;

    private String productName;

    private BigDecimal price;

    private BigDecimal costPrice;

    private BigDecimal eachAmount;

    private BigDecimal discountPrice;

    private BigDecimal agentPrice;

    private BigDecimal managerPrice;

    private Integer status;

    private Integer changeStatus;

}
