package com.yunji.storage.event;

import lombok.Data;

@Data
public class StockStatusEvent {
    private Long businessId;
    private String businessCode;
    private Integer businessType;
    private Integer storageStatus;

    public StockStatusEvent(Long businessId, String businessCode, Integer businessType, Integer storageStatus) {
        this.businessCode = businessCode;
        this.businessId = businessId;
        this.businessType = businessType;
        this.storageStatus = storageStatus;
    }
}


