package com.yunji.common.trade.enums;

public enum WechatApiRefundStatus {
    SUCCESS("SUCCESS", "退款成功"),
    FAIL("CLOSED", "退款关闭"),
    PROCESSING("PROCESSING", "退款处理中"),
    ABNORMAL("ABNORMAL", "退款异常"),
    ;

    private final String name;
    private final String description;

    WechatApiRefundStatus(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
