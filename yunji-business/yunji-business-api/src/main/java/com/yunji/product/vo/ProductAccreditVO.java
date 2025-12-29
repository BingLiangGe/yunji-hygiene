package com.yunji.product.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.vo
 * @Title: ProductAccreditVO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 18:17:52      V1.0        HuaAo       新建类
 */

@Data
public class ProductAccreditVO {

    @ApiModelProperty("商品ID")
    private Long productId;

    @ApiModelProperty("授权 0-开启 1-停用")
    private Integer accreditStatus;

    @ApiModelProperty("网点ID")
    private Long siteId;

    @ApiModelProperty("商品上限")
    private Integer ceilingQuantity;

}