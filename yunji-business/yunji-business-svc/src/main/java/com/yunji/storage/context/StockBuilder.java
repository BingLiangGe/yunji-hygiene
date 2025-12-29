package com.yunji.storage.context;

import com.yunji.storage.domain.StockDO;

public class StockBuilder {

    private final StockDO stockDO;

    private StockBuilder() {
        this.stockDO = new StockDO();
    }

    public static StockBuilder builder() {
        return new StockBuilder();
    }

}
