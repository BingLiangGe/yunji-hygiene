package com.yunji.product.dto;

import com.yunji.product.domain.ProductAgentDO;
import com.yunji.product.domain.ProductDO;
import lombok.Data;

@Data
public class ProductAgentPriceDTO {
    private ProductAgentDO productAgent;
    private ProductDO product;

    public ProductAgentPriceDTO(ProductAgentDO productAgent, ProductDO product) {
        this.productAgent = productAgent;
        this.product = product;
    }
}
