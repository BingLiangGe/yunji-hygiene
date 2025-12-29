package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DeviceBindDTO {
    @NotBlank(message = "imei不能为空")
    @ApiModelProperty("imei")
    private String imei;

    @NotBlank(message = "sn不能为空")
    @ApiModelProperty("sn")
    private String sn;

    @NotBlank(message = "二维码不能为空")
    @ApiModelProperty("二维码")
    private String qrCode;

    @ApiModelProperty(hidden = true)
    private String containerType;

    public DeviceBindDTO() {
    }

    public DeviceBindDTO(String qrCode, String imei, String sn) {
        this.qrCode = qrCode;
        this.imei = imei;
        this.sn = sn;
    }
}
