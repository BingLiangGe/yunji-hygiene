package com.yunji.aggregate.model.vo.container;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerUseTemplateVO {
    @ApiModelProperty("网点名称")
    private String siteName;
    @ApiModelProperty("点位名称")
    private String locationName;
    @ApiModelProperty("货柜Id")
    private Long containerId;
    @ApiModelProperty("货柜名称")
    private String containerName;
    @ApiModelProperty("货柜类型名称")
    private String containerTypeName;
    @ApiModelProperty("通道数量")
    private Integer channelNums;
    @ApiModelProperty("模板名称")
    private String templateName;
}
