package com.yunji.storage.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.dto
 * @Title: StockDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-22 15:22:23      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
public class StockDTO {

    @ApiModelProperty("商品ID")
    private Long productId;

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("出入库类型")
    private Integer storageType;

    @ApiModelProperty("商品数量")
    private BigDecimal actualQuantity;

    public StockDTO(Long belongId, Long productId, BigDecimal actualQuantity, Integer storageType) {
        this.actualQuantity = actualQuantity;
        this.belongId = belongId;
        this.productId = productId;
        this.storageType = storageType;
    }
}