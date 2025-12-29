package com.yunji.common.enums.business;

public enum CapacityOperateEnum {
    ADD(0, "加法"),
    SUBTRACT(1, "减法"),
    MULTIPLY(2, "乘法"),
    DIVIDE(3, "除法");
    private final Integer code;
    private final String text;

    CapacityOperateEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public Integer getCode() {
        return code;
    }

    public String getText() {
        return text;
    }
}
