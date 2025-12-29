package com.yunji.aggregate.model.vo.analysis;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunji.common.convert.DecimalLeftTwo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: HomeCurrentDate
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-02 16:58:35      V1.0        HuaAo       首页当日数据
 */
@Data
public class HomeCurrentVO {

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty("今日销售总额")
    private BigDecimal orderAmount;

    @ApiModelProperty("今日销售笔数")
    private Integer orderNums;

    @ApiModelProperty("本月销售笔数")
    private Integer monthOrderNums;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty("今日销售收益")
    private BigDecimal orderEarns;
    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty("本月销售收益")
    private BigDecimal monthOrderEarns;


    @ApiModelProperty("今日售后笔数")
    private Integer orderRefund;
}