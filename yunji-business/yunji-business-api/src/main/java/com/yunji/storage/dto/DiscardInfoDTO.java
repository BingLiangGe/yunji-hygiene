package com.yunji.storage.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.dto
 * @Title: DiscardInfoDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-24 14:25:52      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscardInfoDTO {

    @ApiModelProperty("详情ID")
    private Long infoId;

    @ApiModelProperty(value = "商品ID", required = true)
    private Long productId;

    @ApiModelProperty(value = "商品sku", required = true)
    private String productSku;

    @ApiModelProperty(value = "商品名称", required = true)
    private String productName;

    @ApiModelProperty(value = "调拨数量", required = true)
    private BigDecimal discardAmount;

    @ApiModelProperty(value = "单位ID", required = true)
    private Long unitId;

    @ApiModelProperty(value = "单位名称", required = true)
    private String unitName;

}