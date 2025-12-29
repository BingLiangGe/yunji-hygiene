package com.yunji.cabinet.dto;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FillCargoDTO extends PageDTO {

    @ApiModelProperty("维护ID")
    private Long maintainId;
}
