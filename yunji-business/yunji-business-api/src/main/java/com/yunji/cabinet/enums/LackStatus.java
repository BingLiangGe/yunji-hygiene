package com.yunji.cabinet.enums;

import com.yunji.common.utils.bean.BeanUtils;

public enum LackStatus {

    NO(0, "正常"),
    YES(1, "缺货");
    private final Integer code;
    private final String text;

    LackStatus(Integer code, String text) {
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
        LackStatus[] enums = LackStatus.values();
        for (LackStatus e : enums) {
            if (e.code.equals(code)) {
                return e.text;
            }
        }
        return null;
    }
}
