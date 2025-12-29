package com.yunji.base.params;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: PlatformEarnsParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-09 16:02:14      V1.0        HuaAo       新建类
 */

public class PlatformEarnsParam {


    @ApiModelProperty("统计类型 0-按天统计 1-按月统计 2-按年统计")
    private Integer statsType;

    @ApiModelProperty("商品Ids")
    private Long[] productIds;

    @ApiModelProperty("商品类型")
    private Integer productType;

    @ApiModelProperty("开始时间")
    private String beginDay;

    @ApiModelProperty("结束时间")
    private String closeDay;

    public Integer getStatsType() {
        return statsType;
    }

    public void setStatsType(Integer statsType) {
        this.statsType = statsType;
    }

    public Long[] getProductIds() {
        return productIds;
    }

    public void setProductIds(Long[] productIds) {
        this.productIds = productIds;
    }

    public Integer getProductType() {
        return productType;
    }

    public void setProductType(Integer productType) {
        this.productType = productType;
    }

    public String getBeginDay() {
        return beginDay;
    }

    public void setBeginDay(String beginDay) {
        this.beginDay = beginDay;
    }

    public String getCloseDay() {
        return closeDay;
    }

    public void setCloseDay(String closeDay) {
        this.closeDay = closeDay;
    }
}