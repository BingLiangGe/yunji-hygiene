package com.yunji.cabinet.enums;

import com.yunji.common.utils.bean.BeanUtils;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.enums
 * @Title: MaintainStatus
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-01 16:12:34      V1.0        HuaAo       新建类
 */

public enum MaintainStatus {
    UNCOMPLETED(0, "未完成"),
    COMPLETED(1, "已完成");
    private final Integer code;
    private final String text;

    MaintainStatus(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public Integer getCode() {
        return code;
    }

    public String getText() {
        return text;
    }

    public static String get(String code) {
        if (BeanUtils.isNull(code)) {
            return null;
        }
        MaintainStatus[] enums = MaintainStatus.values();
        for (MaintainStatus e : enums) {
            if (e.code.equals(code)) {
                return e.text;
            }
        }
        return null;
    }
}