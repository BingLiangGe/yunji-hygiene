package com.yunji.cabinet.params;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.params
 * @Title: CabinetVersionLogParam
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-02 16:49:53      V1.0        HuaAo       新建类
 */

public class CabinetVersionLogParam {

    @ApiModelProperty("日志ID")
    @Excel(name = "日志ID")
    private Long logId;

    @ApiModelProperty("版本文件ID")
    @Excel(name = "版本文件ID")
    private Long fileId;

    @ApiModelProperty("版本文件名称")
    @Excel(name = "版本文件名称")
    private String fileName;

    @ApiModelProperty("货柜ID")
    @Excel(name = "货柜ID")
    private Long containerId;

    @ApiModelProperty("货柜IMEI码")
    @Excel(name = "货柜IMEI码")
    private String chipImei;

    @ApiModelProperty("货柜二维码")
    @Excel(name = "货柜二维码")
    private String qrcode;

    @ApiModelProperty("状态")
    @Excel(name = "状态")
    private Integer status;

    public Long getLogId() {
        return logId;
    }

    public void setLogId(Long logId) {
        this.logId = logId;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getContainerId() {
        return containerId;
    }

    public void setContainerId(Long containerId) {
        this.containerId = containerId;
    }

    public String getChipImei() {
        return chipImei;
    }

    public void setChipImei(String chipImei) {
        this.chipImei = chipImei;
    }

    public String getQrcode() {
        return qrcode;
    }

    public void setQrcode(String qrcode) {
        this.qrcode = qrcode;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "CabinetVersionLogParam{" +
                "logId=" + logId +
                ", fileId=" + fileId +
                ", fileName='" + fileName + '\'' +
                ", containerId=" + containerId +
                ", chipImei='" + chipImei + '\'' +
                ", qrcode='" + qrcode + '\'' +
                ", status=" + status +
                '}';
    }
}