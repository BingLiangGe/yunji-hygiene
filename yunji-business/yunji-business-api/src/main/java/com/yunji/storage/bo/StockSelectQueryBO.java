package com.yunji.storage.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class StockSelectQueryBO {

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("商品ID")
    private Long productId;

    public StockSelectQueryBO(Long belongId, Long productId) {
        this.belongId = belongId;
        this.productId = productId;
    }
}
