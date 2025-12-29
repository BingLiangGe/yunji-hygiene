package com.yunji.base.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SiteLocationTypeParam extends PageDTO {

    @ApiModelProperty("点位类型名称")
    private String locationTypeName;

}
