package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Arrays;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.dto
 * @Title: CabinetVersionDTO
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-01 17:32:25      V1.0        HuaAo       新建类
 */

public class CabinetVersionDTO {

    @ApiModelProperty(value = "货柜ID数组", required = true)
    private Long[] containerIds;

    @ApiModelProperty(value = "版本文件ID", required = true)
    private Long fileId;

    public Long[] getContainerIds() {
        return containerIds;
    }

    public void setContainerIds(Long[] containerIds) {
        this.containerIds = containerIds;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    @Override
    public String toString() {
        return "CabinetVersionDTO{" +
                "containerIds=" + Arrays.toString(containerIds) +
                ", fileId=" + fileId +
                '}';
    }
}