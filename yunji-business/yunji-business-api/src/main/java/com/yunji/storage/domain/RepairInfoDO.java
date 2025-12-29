package com.yunji.storage.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.domain
 * @Title: RepairInfo
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-27 19:38:26      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("v3_repair_info")
public class RepairInfoDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = -5968033567249216093L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("详情ID")
    @Excel(name = "详情ID", width = 15)
    private Long infoId;

    @ApiModelProperty("所属单位ID")
    @Excel(name = "所属单位ID", width = 15)
    private Long belongId;

    @ApiModelProperty("坏返单据ID")
    @Excel(name = "坏返单据ID", width = 15)
    private Long repairId;

    @ApiModelProperty("坏返单据Code")
    @Excel(name = "坏返单据Code", width = 15)
    private String repairCode;

    @ApiModelProperty(value = "商品ID", required = true)
    @Excel(name = "商品ID", width = 15)
    private Long productId;

    @ApiModelProperty(value = "商品sku", required = true)
    @Excel(name = "商品sku", width = 15)
    private String productSku;

    @ApiModelProperty(value = "商品名称", required = true)
    @Excel(name = "商品名称", width = 15)
    private String productName;

    @ApiModelProperty(value = "坏返数量", required = true)
    @Excel(name = "坏返数量", width = 15)
    private BigDecimal repairAmount;

    @ApiModelProperty(value = "商品单位ID", required = true)
    @Excel(name = "商品单位ID", width = 15)
    private Long unitId;

    @ApiModelProperty("商品单位名称")
    @Excel(name = "商品单位名称", width = 15)
    private String unitName;

    @ApiModelProperty("备注信息")
    @Excel(name = "备注信息", width = 15)
    private String remarks;
}