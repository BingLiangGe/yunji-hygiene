package com.yunji.cabinet.enums;

import com.yunji.common.utils.bean.BeanUtils;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.enums
 * @Title: AccreditStatus
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-06 17:39:24      V1.0        HuaAo       审核状态
 */

public enum AccreditStatus {

    NOT_ACCREDIT(0, "无权限"),
    HAVE_ACCREDIT(1, "有权限");
    private final Integer code;
    private final String text;

    AccreditStatus(Integer code, String text) {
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
        AccreditStatus[] enums = AccreditStatus.values();
        for (AccreditStatus e : enums) {
            if (e.code.equals(code)) {
                return e.text;
            }
        }
        return null;
    }
}