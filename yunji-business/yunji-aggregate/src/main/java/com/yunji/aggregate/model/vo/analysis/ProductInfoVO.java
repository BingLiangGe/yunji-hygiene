package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: ProductInfoData
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 14:51:35      V1.0        HuaAo       新建类
 */
@Data
public class ProductInfoVO {

    @ApiModelProperty("商品数量")
    private Integer productNums;

    @ApiModelProperty("可用库存")
    private BigDecimal usableStock;

    @ApiModelProperty("库存不足")
    private Integer lowStock;
}