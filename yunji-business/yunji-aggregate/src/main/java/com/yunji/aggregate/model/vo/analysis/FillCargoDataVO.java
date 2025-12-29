package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.vo
 * @Title: FillCargoDataVO
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-06-19 14:47:17      V1.0        HuaAo       新建类
 */
@Data
public class FillCargoDataVO {

    @ApiModelProperty("待补点位")
    private Integer locationNums;

    @ApiModelProperty("待补货商品数量")
    private Integer productNums;

    @ApiModelProperty("待补货柜数量")
    private Integer containerNums;

    @ApiModelProperty("无货货柜数量")
    private Integer withoutContainerNums;

    @ApiModelProperty("缺货货柜数量")
    private Integer lackContainerNums;

    @ApiModelProperty("今日已补货次数")
    private Integer todayFillCargoNums;

    @ApiModelProperty("总共已补货次数")
    private Integer totalFillCargoNums;

    @ApiModelProperty("今日已补货商品数")
    private Integer todayProductNums;

    @ApiModelProperty("总共补货商品数")
    private Integer totalProductNums;

}