package com.yunji.aggregate.model.vo.analysis;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunji.aggregate.convert.ITimeSeriesFill;
import com.yunji.common.convert.DecimalLeftTwo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: AdminSaleTrend
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-03 14:07:21      V1.0        HuaAo       新建类
 */
@Data
public class SaleTrendVO implements ITimeSeriesFill {

    @ApiModelProperty("日期")
    private String date;

    @ApiModelProperty("销售金额")
    @JsonSerialize(using = DecimalLeftTwo.class)
    private BigDecimal orderAmount = BigDecimal.ZERO;

    @ApiModelProperty("成本")
    @JsonSerialize(using = DecimalLeftTwo.class)
    private BigDecimal costPrice = BigDecimal.ZERO;

    @ApiModelProperty("毛利")
    @JsonSerialize(using = DecimalLeftTwo.class)
    private BigDecimal grossPrice = BigDecimal.ZERO;

    @ApiModelProperty("销售笔数")
    private Integer orderNums = 0;

    @Override
    public String getTimeStr() {
        return date;
    }

    @Override
    public void setTimeStr(String time) {
        setDate(time);
    }
}