package com.yunji.storage.enums;

import java.util.Objects;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.enums
 * @Title: DeletableStatus
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-24 18:00:55      V1.0        HuaAo       新建类
 */

public enum DeletableStatus {
    CAN_NOT(0, "不可删除"),
    CAN(1, "可删除");

    private final Integer code;
    private final String text;

    DeletableStatus(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public Integer getCode() {
        return code;
    }

    public String getText() {
        return text;
    }

    public static String get(Integer code) {
        DeletableStatus[] enums = DeletableStatus.values();
        for (DeletableStatus e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}