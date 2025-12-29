package com.yunji.common.model.cache;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductBelongCacheDTO {
    private ProductCacheDTO productDTO;
    private ProductAgentCacheDTO productAgentDTO;
}
