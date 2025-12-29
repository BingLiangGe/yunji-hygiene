package com.yunji.storage.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StockListQueryBO {

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("商品ID")
    private Long productId;

    public StockListQueryBO(Long belongId) {
        this.belongId = belongId;
    }

    public StockListQueryBO(Long belongId, Long productId) {
        this.belongId = belongId;
        this.productId = productId;
    }
}
