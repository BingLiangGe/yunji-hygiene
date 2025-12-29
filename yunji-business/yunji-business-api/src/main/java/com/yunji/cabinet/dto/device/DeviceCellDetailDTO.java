package com.yunji.cabinet.dto.device;

import com.yunji.common.model.cache.ProductCacheDTO;
import lombok.Data;

@Data
public class DeviceCellDetailDTO {
    private Integer deviceQuantity;
    private Integer ordinal;
    private Long productId;
    private String sku;
    private String productName;

    public DeviceCellDetailDTO() {
    }

    public DeviceCellDetailDTO(Integer ordinal, ProductCacheDTO p, Integer deviceQuantity) {
        this.deviceQuantity = deviceQuantity;
        this.ordinal = ordinal;
        this.productId = p.getId();
        this.sku = p.getSku();
        this.productName = p.getProductName();
    }

}
