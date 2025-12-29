package com.yunji.cabinet.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.params
 * @Title: CabinetVersionParam
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-01 15:49:44      V1.0        HuaAo       新建类
 */
@Data
public class CabinetVersionParam extends PageDTO {

    @ApiModelProperty("版本文件ID")
    private Long fileId;

    @ApiModelProperty("版本文件名称")
    private String fileName;

    @ApiModelProperty("版本文件路径")
    private String filePath;

    @ApiModelProperty("版本")
    private String version;

    @ApiModelProperty("设备类型")
    private String chipType;
}