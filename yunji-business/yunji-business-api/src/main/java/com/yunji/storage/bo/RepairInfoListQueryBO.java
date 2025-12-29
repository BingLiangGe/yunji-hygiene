package com.yunji.storage.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.params
 * @Title: RepairInfoParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-28 11:54:24      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairInfoListQueryBO {

    @ApiModelProperty("详情ID")
    private Long infoId;

    @ApiModelProperty("所属单位ID")
    private Long belongId;

    @ApiModelProperty("坏返单据ID")
    private Long repairId;

    @ApiModelProperty("坏返单据Code")
    private String repairCode;

    @ApiModelProperty("商品ID")
    private Long productId;

}