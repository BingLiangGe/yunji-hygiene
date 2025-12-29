package com.yunji.cabinet.dto;


import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author : peter-zhu
 * @date : 2024/10/31 19:24
 * @description : TODO
 **/
@Data
public class CabinetCycleDTO extends PageDTO {
    @NotNull(message = "容器ID不能为空")
    @ApiModelProperty(value = "容器ID", required = true, example = "500")
    private Long containerId;

    @NotNull(message = "记录类型 0 离线  1 在线")
    @ApiModelProperty(value = "记录类型 0 离线  1 在线", required = true, example = "0")
    private Integer cycleType;
}
