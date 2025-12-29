package com.yunji.cabinet.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TakeDeliverParam extends PageDTO {

    @ApiModelProperty("取货ID")
    private Long takeId;

    @ApiModelProperty("取货Code")
    private String takeCode;

}
