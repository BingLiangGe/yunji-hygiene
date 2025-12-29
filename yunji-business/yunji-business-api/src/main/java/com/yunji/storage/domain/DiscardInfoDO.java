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
 * @Title: DiscardInfo
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-22 10:49:06      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("v3_discard_info")
public class DiscardInfoDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = 7757106068880281051L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("详情ID")
    @Excel(name = "详情ID", width = 15)
    private Long infoId;

    @ApiModelProperty("所属单位ID")
    @Excel(name = "所属单位ID", width = 15)
    private Long belongId;

    @ApiModelProperty("报废单据ID")
    @Excel(name = "报废单据ID", width = 15)
    private Long discardId;

    @ApiModelProperty("报废单据单号")
    @Excel(name = "报废单据单号", width = 15)
    private String discardCode;

    @ApiModelProperty("商品ID")
    @Excel(name = "商品ID", width = 15)
    private Long productId;

    @ApiModelProperty("商品sku")
    @Excel(name = "商品sku", width = 15)
    private String productSku;

    @ApiModelProperty("商品名称")
    @Excel(name = "商品名称", width = 15)
    private String productName;

    @ApiModelProperty("报废数量")
    @Excel(name = "报废数量", width = 15)
    private BigDecimal discardAmount;

    @ApiModelProperty("商品单位ID")
    @Excel(name = "商品单位ID", width = 15)
    private Long unitId;

    @ApiModelProperty("商品单位名称")
    @Excel(name = "商品单位名称", width = 15)
    private String unitName;

    @ApiModelProperty("备注信息")
    @Excel(name = "备注信息", width = 15)
    private String remarks;
}