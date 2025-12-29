package com.yunji.common.trade.entity.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentBO {
    private String tradeNo;
    // 支付宝是手机号  微信是openId
    private String userSign;
}
