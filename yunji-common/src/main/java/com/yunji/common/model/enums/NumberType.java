package com.yunji.common.model.enums;


import com.yunji.common.utils.bean.BeanUtils;

import java.util.Objects;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.common.sms.enums
 * @Title: NumberType
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-11 16:29:31      V1.0        HuaAo       新建类
 */

public enum NumberType {

    PHONE(0, "手机"),
    EMAIL(1, "邮箱"),
    ;

    private final Integer code;
    private final String text;

    NumberType(Integer code, String text) {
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
        if (BeanUtils.isNull(code)) {
            return null;
        }
        NumberType[] enums = NumberType.values();
        for (NumberType e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}