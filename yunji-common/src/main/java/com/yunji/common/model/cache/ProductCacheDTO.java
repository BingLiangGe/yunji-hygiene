package com.yunji.common.model.cache;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductCacheDTO {

    @Excel(name = "商品ID", width = 15)
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("上架状态：0-&gt;下架;1-&gt;上架")
    private Long publishStatus;

    @ApiModelProperty("sku")
    private String sku;

    @ApiModelProperty("商品类型")
    private Integer productType;

    @ApiModelProperty("商品名称")
    private String productName;

    @ApiModelProperty("商品类型名称")
    private String productTypeName;

    @ApiModelProperty("商品描述")
    private String subTitle;

    @ApiModelProperty("销量")
    private Long sale;

    @ApiModelProperty("销售价")
    private BigDecimal price;

    @ApiModelProperty("成本价")
    private BigDecimal costPrice;

    @ApiModelProperty("折扣价")
    private BigDecimal discountPrice;

    @ApiModelProperty("商品厚度")
    private BigDecimal productHeight;

    @ApiModelProperty("底部高度")
    private BigDecimal bottomHeight;

    @ApiModelProperty("最高折扣价")
    private BigDecimal maxDiscountPrice;

    @ApiModelProperty("最小折扣价")
    private BigDecimal minDiscountPrice;

    @ApiModelProperty("单位（数量）")
    private Integer unitAmount;

    @ApiModelProperty("授权类型（0-指定代理商 1-全部授权）")
    private Integer grantType;

    @ApiModelProperty("关键词")
    private String keywords;

    @ApiModelProperty("备注")
    private String note;

    @ApiModelProperty("画册图片，连产品图片限制为5张，以逗号分割")
    private String albumPics;

    @ApiModelProperty("商品详情网页内容")
    private String detailHtml;

    @ApiModelProperty("重要属性")
    private String importantAttributes;

    @ApiModelProperty("其他属性")
    private String otherAttributes;

    @ApiModelProperty("单位ID")
    private Long unitId;

    @ApiModelProperty("单位名称")
    private String unitName;

    @ApiModelProperty("品牌ID")
    private Long brandId;

    @ApiModelProperty("品牌名称")
    private String brandName;

    @ApiModelProperty("排序")
    private Long sort;

    @ApiModelProperty("商品属性")
    private List<ProductAttrCacheDTO> attrValues;
}
