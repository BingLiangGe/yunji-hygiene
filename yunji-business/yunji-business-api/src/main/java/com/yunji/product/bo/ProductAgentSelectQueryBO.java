package com.yunji.product.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductAgentSelectQueryBO {

    private Long belongId;
    private Long agentId;
    private Long mangerId;
    private Long productId;
    private Integer status;
    private String userType;

}
