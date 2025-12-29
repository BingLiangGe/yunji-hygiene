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
public class ContainerUpdateDTO {
    @NotNull(message = "货柜ID不能为空")
    @ApiModelProperty("货柜ID")
    private Long containerId;
    @ApiModelProperty("货柜名称")
    private String containerName;
    @ApiModelProperty("网点ID")
    private Long siteId;
    @ApiModelProperty("点位ID")
    private Long locationId;
    @ApiModelProperty("模板ID")
    private Long templateId;
    @ApiModelProperty("是否清空")
    private boolean empty;
    @ApiModelProperty("维修状态 0-运营中 1-维修中")
    private Integer repairStatus;
    @ApiModelProperty("格子列表")
    private List<ContainerCellDTO> cells;
}
