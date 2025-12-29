package com.yunji.storage.event;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/3/18 15:20
 * @description : TODO
 **/
@Data
public class StockModifyEvent {
    private Long belongId;
    private Long businessId;
    private String businessCode;

    public StockModifyEvent(Long belongId, String businessCode, Long businessId) {
        this.belongId = belongId;
        this.businessCode = businessCode;
        this.businessId = businessId;
    }
}
