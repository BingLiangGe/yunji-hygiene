package com.yunji.aggregate.model.dto.base;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductAgentCountParam {
    private Long belongId;
    private Integer status;
}
