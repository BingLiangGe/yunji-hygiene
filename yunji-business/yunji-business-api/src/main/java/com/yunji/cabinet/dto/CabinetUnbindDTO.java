package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CabinetUnbindDTO {

    @ApiModelProperty("网点ID")
    private Long siteId;
//    @ApiModelProperty("货柜Ids")
//    private List<Long> cabinetIds;

}
