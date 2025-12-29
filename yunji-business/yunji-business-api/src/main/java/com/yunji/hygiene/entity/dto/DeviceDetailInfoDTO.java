package com.yunji.hygiene.entity.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeviceDetailInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    public DeviceDetailInfoDTO() {
    }

    public DeviceDetailInfoDTO(Integer ordinal, Integer distance, Integer motorStatus,Integer productQuantity,Integer quantityAvailable,Integer deviceQuantity
                    ,Long productId) {
        this.distance = distance;
        this.motorStatus = motorStatus;
        this.ordinal = ordinal;
        this.productQuantity = productQuantity;
        this.quantityAvailable = quantityAvailable;
        this.deviceQuantity = deviceQuantity;
        this.productId = productId;
    }


    private Integer ordinal;  // 格子号
    private Integer distance = 0;  // 距离
    private Integer motorStatus;  // 马达状态
    private Integer quantityAvailable; // 是否有货
    private Integer deviceQuantity = 0; //实际设备检测数量
    private Long productId;
    private Integer productQuantity = 0; // 当时格子的数量
    private String sku;
    private String productName;
}
