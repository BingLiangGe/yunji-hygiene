package com.yunji.common.trade.entity.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrCodePayBO {

    private String productName;
    private String tradeNo;
    private BigDecimal amount;

}
