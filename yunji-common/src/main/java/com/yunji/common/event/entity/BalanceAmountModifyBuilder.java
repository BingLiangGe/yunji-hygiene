package com.yunji.common.event.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/12/16 13:55
 * @description : TODO
 **/
@Data
public class BalanceAmountModifyBuilder {
    private BalanceAmountDTO balanceAmountDTO;


    private BalanceAmountModifyBuilder() {
        this.balanceAmountDTO = new BalanceAmountDTO();
    }

    public static BalanceAmountModifyBuilder builder() {
        return new BalanceAmountModifyBuilder();
    }

    public BalanceAmountModifyBuilder accountId(Long accountId) {
        this.balanceAmountDTO.setAccountId(accountId);
        return this;
    }

    public BalanceAmountModifyBuilder frozenAmount(BigDecimal frozenAmount) {
        this.balanceAmountDTO.setFrozenAmount(frozenAmount);
        return this;
    }

    public BalanceAmountModifyBuilder cashAmount(BigDecimal cashAmount) {
        this.balanceAmountDTO.setCashAmount(cashAmount);
        return this;
    }

    public BalanceAmountModifyBuilder remainAmount(BigDecimal remainAmount) {
        this.balanceAmountDTO.setRemainAmount(remainAmount);
        return this;
    }

    public BalanceAmountDTO build() {
        return this.balanceAmountDTO;
    }


}
