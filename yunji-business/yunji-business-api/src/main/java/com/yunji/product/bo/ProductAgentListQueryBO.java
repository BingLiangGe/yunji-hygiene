package com.yunji.product.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductAgentListQueryBO {

    private Long productId;

    private Long belongId;

    private Long agentId;

    private Long managerId;

    private Integer status;

    private String userType;

}
