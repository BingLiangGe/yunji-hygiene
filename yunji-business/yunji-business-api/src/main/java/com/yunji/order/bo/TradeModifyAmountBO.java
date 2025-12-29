package com.yunji.order.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/17 15:31
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class TradeModifyAmountBO extends TradeModifyStatusBO {
    private BigDecimal accountAmt;

    public TradeModifyAmountBO(Long tradeId, BigDecimal accountAmt, Integer newStatus, List<Integer> oldStatus) {
        super(tradeId, newStatus, oldStatus);
        this.accountAmt = accountAmt;
    }

}
