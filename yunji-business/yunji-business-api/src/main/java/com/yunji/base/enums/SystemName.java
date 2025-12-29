package com.yunji.base.enums;

import java.util.Objects;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.enums
 * @Title: SystemName
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-24 17:58:43      V1.0        HuaAo       新建类
 */

public enum SystemName {
    ENABLED(1, "系统");

    private final Integer code;

    private final String text;

    SystemName(Integer code, String text) {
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
        SystemName[] enums = SystemName.values();
        for (SystemName e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}