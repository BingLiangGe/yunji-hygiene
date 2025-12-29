package com.yunji.aggregate.model.vo.container;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.vo
 * @Title: FillCargoProductVO
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-06-19 11:35:36      V1.0        HuaAo       补货商品列表
 */
@Data
public class FillCargoProductVO {

    @ApiModelProperty(value = "商品ID")
    @Excel(name = "商品ID", width = 15)
    private Long productId;

    @ApiModelProperty(value = "商品名称")
    @Excel(name = "商品名称", width = 15)
    private String productName;

    @ApiModelProperty(value = "商品图片")
    @Excel(name = "商品图片")
    private String albumPics;

    @ApiModelProperty(value = "补货数量")
    @Excel(name = "补货数量")
    private Integer nums;

    @ApiModelProperty(value = "具体信息")
    @Excel(name = "具体信息")
    private List<FillCargoContainerVO> list;

    @ApiModelProperty("已售时间")
    private String offlineTime;

    @ApiModelProperty("格子状态 0-无货 1-有货 2-缺货")
    private String cellStatus;

    @ApiModelProperty("格子更新时间")
    private String updateTime;

}