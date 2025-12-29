package com.yunji.hygiene.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author : peter-zhu
 * @date : 2025/9/27 17:03
 * @description : TODO
 **/
@Data
public class DeviceQueueDTO implements Serializable {
    private String imei;
    private Boolean online;

    public DeviceQueueDTO() {
    }

    public DeviceQueueDTO(String imei, Boolean online) {
        this.imei = imei;
        this.online = online;
    }
}
