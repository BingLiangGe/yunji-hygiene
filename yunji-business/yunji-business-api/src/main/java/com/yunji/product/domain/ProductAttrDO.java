package com.yunji.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.domain
 * @Title: ProductAttr
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-14 17:36:57      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@TableName("v3_product_attr")
@Data
@NoArgsConstructor
public class ProductAttrDO extends BaseDelFlagDO implements Serializable {
    private static final long serialVersionUID = 6738075908706153608L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("关联ID")
    @Excel(name = "关联ID", width = 15)
    private Long bindId;

    @ApiModelProperty("商品ID")
    @Excel(name = "商品ID", width = 15)
    private Long productId;

    @ApiModelProperty("属性ID")
    @Excel(name = "属性ID", width = 15)
    private Long attrId;

    @ApiModelProperty("属性名")
    @Excel(name = "属性名", width = 15)
    private String attrName;

    @ApiModelProperty("属性值ID")
    @Excel(name = "属性值ID", width = 15)
    private Long valueId;

    @ApiModelProperty("属性值")
    @Excel(name = "属性值", width = 15)
    private String attrValue;
}