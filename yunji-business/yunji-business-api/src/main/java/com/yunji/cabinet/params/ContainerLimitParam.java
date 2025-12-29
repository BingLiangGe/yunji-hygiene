package com.yunji.cabinet.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ContainerLimitParam extends PageDTO {
    @ApiModelProperty("商品ID")
    private Long productId;
    @ApiModelProperty("底板ID")
    private String typeCode;

}
