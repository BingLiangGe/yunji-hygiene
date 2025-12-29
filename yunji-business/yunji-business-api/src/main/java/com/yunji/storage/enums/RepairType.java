package com.yunji.storage.enums;

import java.util.Objects;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.enums
 * @Title: HandleType
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-29 11:05:40      V1.0        HuaAo       新建类
 */

public enum RepairType {

    RETURN(1, "返厂"),
    DISCARD(2, "报废");

    private final Integer code;
    private final String text;

    RepairType(Integer code, String text) {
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
        RepairType[] enums = RepairType.values();
        for (RepairType e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}