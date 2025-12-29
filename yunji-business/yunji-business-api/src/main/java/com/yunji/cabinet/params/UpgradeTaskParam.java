package com.yunji.cabinet.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UpgradeTaskParam extends PageDTO {

    @ApiModelProperty("任务编码")
    private String taskCode;

    @ApiModelProperty("任务名称")
    private String taskName;

    @ApiModelProperty("芯片类型")
    private String chipType;

    @ApiModelProperty("软件版本")
    private String version;

    @ApiModelProperty("任务状态 0-待开始 2-进行中 3-已完成 4-已取消")
    private Integer taskStatus;
}
