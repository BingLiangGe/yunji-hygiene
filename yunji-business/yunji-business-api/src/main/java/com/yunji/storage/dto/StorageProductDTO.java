package com.yunji.storage.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class StorageProductDTO {

    private Long productId;
    private BigDecimal allStock = BigDecimal.ZERO;
    private BigDecimal usableStock = BigDecimal.ZERO;
    private BigDecimal disableStock = BigDecimal.ZERO;
    private BigDecimal frozenStock = BigDecimal.ZERO;

    public StorageProductDTO(Long productId, BigDecimal allStock, BigDecimal frozenStock) {
        this.allStock = allStock;
        this.frozenStock = frozenStock;
        this.productId = productId;
    }

    public StorageProductDTO(Long productId, BigDecimal allStock, BigDecimal usableStock, BigDecimal disableStock, BigDecimal frozenStock) {
        this.productId = productId;
        this.allStock = allStock;
        this.usableStock = usableStock;
        this.disableStock = disableStock;
        this.frozenStock = frozenStock;
    }
}
