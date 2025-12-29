package com.yunji.cabinet.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SpecificUpgradeCabinetVO {

    @ApiModelProperty("货柜ID")
    private Long containerId;

    @ApiModelProperty("货柜名称")
    private String containerName;

    @ApiModelProperty("网点名称")
    private String siteName;

    @ApiModelProperty("货柜类型")
    private String typeCode;

    @ApiModelProperty("状态 0-离线 1-在线")
    private Integer onlineStatus;

    @ApiModelProperty("休眠状态 0-未唤醒 1-已唤醒")
    private Integer sleepStatus;

    @ApiModelProperty("代理名称")
    private String agentName;

    @ApiModelProperty("芯片类型")
    private String chipType;

    @ApiModelProperty("软件版本")
    private String version;

}
