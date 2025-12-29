package com.yunji.cabinet.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UpgradeInfoParam extends PageDTO {

    @ApiModelProperty("任务编码")
    private String taskCode;

    @ApiModelProperty("货柜名称")
    private String containerName;

    @ApiModelProperty("代理商名称")
    private String agentName;

    @ApiModelProperty("网点名称")
    private String siteName;

    @ApiModelProperty("芯片类型")
    private String chipType;

    @ApiModelProperty("软件版本")
    private String version;

    @ApiModelProperty("任务状态 0-待开始 2-进行中 3-已完成 4-已取消")
    private Integer infoStatus;
}
