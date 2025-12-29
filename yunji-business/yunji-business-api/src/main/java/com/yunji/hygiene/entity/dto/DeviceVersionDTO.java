package com.yunji.hygiene.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author : peter-zhu
 * @date : 2025/9/28 10:38
 * @description : TODO
 **/
@Data
public class DeviceVersionDTO implements Serializable {
    private String imei;
    private String version;

    public DeviceVersionDTO() {
    }

    public DeviceVersionDTO(String imei, String version) {
        this.imei = imei;
        this.version = version;
    }
}
