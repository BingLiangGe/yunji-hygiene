package com.yunji.product.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductOrderBO {

    private Long productId;
    private Long belongId;
    private String belongType;

}
