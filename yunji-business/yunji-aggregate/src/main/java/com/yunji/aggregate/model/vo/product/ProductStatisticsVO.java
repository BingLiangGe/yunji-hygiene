package com.yunji.aggregate.model.vo.product;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatisticsVO {

    @Excel(name = "商品ID", width = 15)
    private Long id;

    @Excel(name = "上架状态", readConverterExp = "0=下架,1=上架", width = 15)
    @ApiModelProperty("上架状态：0-&gt;下架;1-&gt;上架")
    private Long publishStatus;

    @ApiModelProperty("sku")
    private String sku;

    @Excel(name = "商品类型", width = 15)
    @ApiModelProperty("商品类型")
    private Integer productType;

    @ApiModelProperty("商品类型名称")
    private String productTypeName;

    @Excel(name = "商品名称", width = 15)
    @ApiModelProperty("商品名称")
    private String productName;

    @ApiModelProperty("商品描述")
    private String subTitle;

    @Excel(name = "销量", width = 15)
    @ApiModelProperty("销量")
    private Long sale = 0L;

    @Excel(name = "销售额", width = 15)
    @ApiModelProperty("销售额")
    private BigDecimal saleAmount;

    @Excel(name = "销售价", width = 15)
    @ApiModelProperty("销售价")
    private BigDecimal price;

    @Excel(name = "成本价", width = 15)
    @ApiModelProperty("成本价")
    private BigDecimal costPrice;

    @Excel(name = "折扣价", width = 15)
    @ApiModelProperty("折扣价")
    private BigDecimal discountPrice;

    @Excel(name = "代理折扣价", width = 15)
    @ApiModelProperty("代理折扣价")
    @TableField(exist = false)
    private BigDecimal agentDiscountPrice;

    @Excel(name = "最高折扣价", width = 15)
    @ApiModelProperty("最高折扣价")
    private BigDecimal maxDiscountPrice;

    @Excel(name = "最小折扣价", width = 15)
    @ApiModelProperty("最小折扣价")
    private BigDecimal minDiscountPrice;

    @Excel(name = "代理商授权价")
    @ApiModelProperty("代理商授权价")
    @TableField(exist = false)
    private BigDecimal agentPrice;

    @Excel(name = "单位（数量）")
    @ApiModelProperty("单位（数量）")
    private Integer unitAmount;

    @ApiModelProperty("授权类型（0-指定代理商 1-全部授权）")
    private Integer grantType;

    @ApiModelProperty("关键词")
    private String keywords;

    @Excel(name = "备注", width = 15)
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

    @ApiModelProperty("品牌ID")
    private Long brandId;

    @ApiModelProperty("单位名称")
    @TableField(exist = false)
    private String unitName;

    @ApiModelProperty("品牌名称")
    @TableField(exist = false)
    private String brandName;

    @ApiModelProperty("商品属性")
    @TableField(exist = false)
    private List<ProductAttrVO> attrValues;

    @Excel(name = "排序", width = 15)
    @ApiModelProperty("排序")
    private Long sort;

    @Excel(name = "代理个数", width = 15)
    @ApiModelProperty("代理个数")
    @TableField(exist = false)
    private Integer agentNums;

    @ApiModelProperty("代理ID集合")
    @TableField(exist = false)
    private Long[] agentIds;

    @ApiModelProperty("删除状态 0-未删除 1-已删除")
    @Excel(name = "删除状态 0-未删除 1-已删除")
    private Integer delFlag;

    @ApiModelProperty("代理设置员工每笔金额")
    @TableField(exist = false)
    private BigDecimal eachAmount;

    @ApiModelProperty("授权状态 0-可自定义 1-不可自定义")
    @TableField(exist = false)
    private Integer accreditStatus;

    @ApiModelProperty("平台销售价")
    @TableField(exist = false)
    private BigDecimal platformPrice;

    @ApiModelProperty("可用库存")
    @TableField(exist = false)
    private BigDecimal usableStock;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("容量上限设置")
    private List<ContainerLimitVO> limitVOList;
}
