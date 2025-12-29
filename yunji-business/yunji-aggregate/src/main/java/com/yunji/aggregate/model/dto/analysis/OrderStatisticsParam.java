package com.yunji.aggregate.model.dto.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/9/5 10:45
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderStatisticsParam extends StatisticsCommonParam {
    @ApiModelProperty("统计类型 1-订单数 2-收益")
    private Integer statisticsOrderType = 1;
    @ApiModelProperty(hidden = true)
    private String statisticsOrderField;
}
