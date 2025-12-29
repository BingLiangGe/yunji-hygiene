package com.yunji.aggregate.model.dto.container;

import com.yunji.aggregate.model.dto.analysis.StatisticsCommonParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FillCargoCountParam extends StatisticsCommonParam {

    @ApiModelProperty(value = "查看类型 0-补货次数 1-商品数量", required = true)
    private Integer viewType;

    @ApiModelProperty("员工ID")
    private Long staffId;

}
