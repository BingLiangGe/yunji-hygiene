package com.yunji.aggregate.model.dto.container;

import com.yunji.aggregate.model.dto.analysis.StatisticsCommonParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FillCargoTopParam extends StatisticsCommonParam {

    @ApiModelProperty("统计类型 1-补货次数 2-商品数")
    private Integer cargoType;

}
