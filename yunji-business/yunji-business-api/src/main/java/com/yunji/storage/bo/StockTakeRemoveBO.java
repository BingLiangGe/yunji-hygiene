package com.yunji.storage.bo;

import lombok.Data;

@Data
public class StockTakeRemoveBO {

    private Long belongId;

    private Integer stocktakeStatus;

    public StockTakeRemoveBO(Long belongId, Integer stocktakeStatus) {
        this.belongId = belongId;
        this.stocktakeStatus = stocktakeStatus;
    }
}
