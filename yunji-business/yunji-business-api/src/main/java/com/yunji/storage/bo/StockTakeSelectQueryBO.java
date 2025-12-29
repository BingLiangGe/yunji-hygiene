package com.yunji.storage.bo;

import lombok.Data;

@Data
public class StockTakeSelectQueryBO {

    private Long belongId;

    private Integer stocktakeStatus;

    private String stocktakeCode;

    public StockTakeSelectQueryBO(String stocktakeCode) {
        this.stocktakeCode = stocktakeCode;
    }

    public StockTakeSelectQueryBO(Long belongId, Integer stocktakeStatus) {
        this.belongId = belongId;
        this.stocktakeStatus = stocktakeStatus;
    }
}
