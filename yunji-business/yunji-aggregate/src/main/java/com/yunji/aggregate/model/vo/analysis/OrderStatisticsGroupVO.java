package com.yunji.aggregate.model.vo.analysis;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunji.common.convert.DecimalLeftTwo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/9/4 11:22
 * @description : TODO
 **/
@Data
public class OrderStatisticsGroupVO {
    @ApiModelProperty("日期")
    private String time;

    @ApiModelProperty("名称 目前有点位名称/网点名称")
    private String name;

    @ApiModelProperty("订单数")
    private Integer orderNums = 0;

//    @ApiModelProperty("订单金额")
//    private BigDecimal orderAmt = BigDecimal.ZERO;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty("分润金额")
    private BigDecimal scaleAmt = BigDecimal.ZERO;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty("占比")
    private BigDecimal ratio = BigDecimal.ZERO;
}
