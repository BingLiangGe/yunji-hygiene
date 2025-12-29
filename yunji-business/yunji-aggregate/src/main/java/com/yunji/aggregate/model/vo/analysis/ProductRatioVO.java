package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: ProductRatio
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-04 14:21:25      V1.0        HuaAo       新建类
 */
@Data
public class ProductRatioVO {
    @ApiModelProperty("商品名称")
    private String productName;

    @ApiModelProperty("销售额")
    private BigDecimal productAmount = BigDecimal.ZERO;

    @ApiModelProperty("销售量")
    private Integer productCount = 0;

    @ApiModelProperty("比例")
    private BigDecimal ratio;
}