package com.yunji.common.event.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/7/19 12:24
 * @description : TODO
 **/
@Data
public class BalanceAmountDTO {
    private Long accountId;
    private String accountName;
    private String accountType;

    @ApiModelProperty(value = "账户余额")
    private BigDecimal remainAmount;

    @ApiModelProperty(value = "冻结金额")
    private BigDecimal frozenAmount;

    @ApiModelProperty(value = "提现收益")
    private BigDecimal cashAmount;

    @ApiModelProperty(value = "累计收益")
    private BigDecimal earnAmount;

    @ApiModelProperty(value = "退款金额")
    private BigDecimal refundAmount;

    @Override
    public String toString() {
        return "BalanceAmountModifyBO{" +
                "accountId=" + accountId +
                ", accountName='" + accountName + '\'' +
                ", remainAmount=" + remainAmount +
                ", frozenAmount=" + frozenAmount +
                ", cashAmount=" + cashAmount +
                ", earnAmount=" + earnAmount +
                ", refundAmount=" + refundAmount +
                '}';
    }
}
