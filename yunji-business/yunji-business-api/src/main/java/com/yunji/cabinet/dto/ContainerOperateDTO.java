package com.yunji.cabinet.dto;

import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.domain.ContainerDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ContainerOperateDTO {
    @ApiModelProperty("货柜信息")
    private ContainerDO containerDO;
    @ApiModelProperty("格子信息")
    private List<ContainerCell> cellList;
}
