package com.yunji.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.domain
 * @Title: ProductBrand
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-14 10:11:33      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@TableName("v3_brand_table")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrandDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = -6906730139612155434L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("品牌ID")
    @Excel(name = "品牌ID", width = 15)
    private Long brandId;

    @ApiModelProperty(value = "品牌名称", required = true)
    @Excel(name = "品牌名称", width = 15)
    private String brandName;

    @ApiModelProperty(value = "排序", required = true)
    @Excel(name = "排序", width = 15)
    private Integer sort;


}