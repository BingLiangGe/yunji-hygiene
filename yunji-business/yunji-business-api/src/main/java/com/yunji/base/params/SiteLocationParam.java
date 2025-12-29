package com.yunji.base.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SiteLocationParam extends PageDTO {

    @ApiModelProperty("点位ID")
    private Long locationId;

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("网点ID")
    private Long siteId;
}
