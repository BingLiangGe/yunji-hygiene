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
 * @Title: Express
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-19 11:53:37      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("v3_express")
public class ExpressDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = -5420224950404910204L;

    @ApiModelProperty("物流ID")
    @Excel(name = "物流ID", width = 15)
    @TableId(type = IdType.AUTO)
    private Long expressId;

    @ApiModelProperty("所属单位ID")
    @Excel(name = "所属单位ID", width = 15)
    private Long belongId;

    @ApiModelProperty("物流公司")
    @Excel(name = "物流公司", width = 15)
    private String expressCompany;

    @ApiModelProperty("物流单号")
    @Excel(name = "物流单号", width = 15)
    private String expressCode;

    @ApiModelProperty("物流运费")
    @Excel(name = "物流运费", width = 15)
    private BigDecimal expressAmount;

    @ApiModelProperty("备注信息")
    @Excel(name = "备注信息", width = 15)
    private String remarks;

}