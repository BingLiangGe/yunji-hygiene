package com.yunji.cabinet.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.vo
 * @Title: ProductCountVO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-23 11:30:09      V1.0        HuaAo       新建类
 */
@Data
public class CellProductCountVO {

    @ApiModelProperty("商品ID")
    private Long productId;

    @ApiModelProperty("数量")
    private BigDecimal nums;

}