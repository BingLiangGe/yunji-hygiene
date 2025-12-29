package com.yunji.common.enums.business;

import java.util.Objects;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.enums
 * @Title: StorageOperateSatus
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-06 14:01:42      V1.0        HuaAo       新建类
 */

public enum StorageOperateSatus {
    NONE(0, "无操作"),
    EXPRESS(1, "已填写物流"),
    ALBUMPICS(2, "已上传附件");

    private final Integer code;
    private final String text;

    StorageOperateSatus(Integer code, String text) {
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
        StorageOperateSatus[] enums = StorageOperateSatus.values();
        for (StorageOperateSatus e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}