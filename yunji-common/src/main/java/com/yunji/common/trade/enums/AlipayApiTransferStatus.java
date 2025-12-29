package com.yunji.common.trade.enums;

import lombok.Getter;

/**
 * @author : peter-zhu
 * @date : 2025/7/24 16:47
 * @description : TODO
 **/
@Getter
public enum AlipayApiTransferStatus {
    SUCCESS("SUCCESS", "转账成功"),
    WAIT_PAY("FAIL", "等待支付"),
    CLOSED("CLOSED", "订单超时关闭"),
    REFUND("SUCCESS", "退票"),
    DEALING("DEALING", "处理中"),
    FAIL("FAIL", "转账失败");
    private final String name;
    private final String description;

    AlipayApiTransferStatus(String name, String description) {
        this.name = name;
        this.description = description;
    }

}
