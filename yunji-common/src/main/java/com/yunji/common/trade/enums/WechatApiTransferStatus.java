package com.yunji.common.trade.enums;

import lombok.Getter;

@Getter
public enum WechatApiTransferStatus {
    ACCEPTED("ACCEPTED", "转账已受理"),
    PROCESSING("PROCESSING", "转账锁定资金"),
    WAIT_USER_CONFIRM("WAIT_USER_CONFIRM", "待收款用户确认"),
    TRANSFERING("TRANSFERING", "转帐中"),
    SUCCESS("SUCCESS", "转账成功"),
    FAIL("FAIL", "转账失败"),
    CANCELING("CANCELING", "转账撤销中"),
    CANCELLED("CANCELLED", "撤销成功"),
    ;

    private final String name;
    private final String description;

    WechatApiTransferStatus(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
