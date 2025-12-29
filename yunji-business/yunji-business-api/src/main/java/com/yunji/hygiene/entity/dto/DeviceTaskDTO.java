package com.yunji.hygiene.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author : peter-zhu
 * @date : 2025/9/27 16:52
 * @description : TODO
 **/
@Data
public class DeviceTaskDTO implements Serializable {
    private Long infoId;
    // 进行中是2  已完成是3
    private Integer status;
    private String imei;

    public DeviceTaskDTO() {
    }

    public DeviceTaskDTO(Long infoId, Integer status,String imei) {
        this.infoId = infoId;
        this.status = status;
        this.imei = imei;
    }
}
