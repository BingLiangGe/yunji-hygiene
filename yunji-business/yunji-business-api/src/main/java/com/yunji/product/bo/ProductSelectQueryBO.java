package com.yunji.product.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductSelectQueryBO {

    private Long productId;
    private Long belongId;

}
