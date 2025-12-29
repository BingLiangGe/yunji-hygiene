package com.yunji.base.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class UpgradeFileUpdateBO {

    @ApiModelProperty("版本ID")
    private Long fileId;

    @ApiModelProperty("版本名称")
    private String fileName;

    @ApiModelProperty("版本文件路径")
    private String filePath;

    @ApiModelProperty("文件版本")
    private String version;

    @ApiModelProperty("设备类型")
    private String chipType;

    @ApiModelProperty("安装包大小")
    private String packSize;
}
