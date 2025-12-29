package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CabinetChangeDTO {

    @NotNull(message = "网点ID不能为空")
    @ApiModelProperty("新网点ID")
    private Long newSiteId;
    @NotNull(message = "点位ID不能为空")
    @ApiModelProperty("新点位ID")
    private Long newLocationId;
    @NotNull
    @ApiModelProperty("货柜Ids")
    private List<Long> containerIds;
    @NotNull
    @ApiModelProperty("模板ID")
    private Long templateId;
    @ApiModelProperty("格子信息")
    private List<ContainerCellDTO> cells;
    @ApiModelProperty("是否清空")
    private boolean empty;
}
