package com.yunji.cabinet.enums;

public enum UnlockStatus {

    UNLOCK(0, "开启"),
    LOCK(1, "关闭");

    private final Integer code;
    private final String text;

    UnlockStatus(Integer code, String text) {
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
