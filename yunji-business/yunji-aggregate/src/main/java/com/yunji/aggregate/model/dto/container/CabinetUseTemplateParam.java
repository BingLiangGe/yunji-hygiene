package com.yunji.aggregate.model.dto.container;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CabinetUseTemplateParam {
    @ApiModelProperty("网点ID")
    private Long siteId;
    @ApiModelProperty("点位ID")
    private Long locationId;
    @ApiModelProperty("货柜类型")
    private String typeCode;
}
