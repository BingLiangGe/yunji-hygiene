package com.yunji.aggregate.model.dto.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ContainerSalesStatsParam extends StatisticsCommonParam {

    @ApiModelProperty("代理商ID")
    private Long agentId;
    @ApiModelProperty("网点ID")
    private Long siteId;
    @ApiModelProperty("点位名称")
    private String locationName;
    @ApiModelProperty("点位类型")
    private Long locationTypeId;
    @ApiModelProperty("货柜名称")
    private String containerName;
}
