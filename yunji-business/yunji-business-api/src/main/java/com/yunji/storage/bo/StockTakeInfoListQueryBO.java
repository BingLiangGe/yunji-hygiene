package com.yunji.storage.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.params
 * @Title: StockTakeInfoParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-30 11:01:49      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockTakeInfoListQueryBO {

    @ApiModelProperty("详情ID")
    private Long infoId;

    @ApiModelProperty("所属单位ID")
    private Long belongId;

    @ApiModelProperty("盘点单ID")
    private Long stocktakeId;

    @ApiModelProperty("盘点单号")
    private String stocktakeCode;

    @ApiModelProperty("盘点结果 0-情况相符 1-盘盈 2-盘亏")
    private Integer stocktakeResult;
}