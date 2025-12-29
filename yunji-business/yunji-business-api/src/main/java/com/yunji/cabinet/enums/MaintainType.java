package com.yunji.cabinet.enums;

import com.yunji.common.utils.bean.BeanUtils;

public enum MaintainType {
    FILL_CARGO(0, "补货");
    private final Integer code;
    private final String text;

    MaintainType(Integer code, String text) {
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
        MaintainType[] enums = MaintainType.values();
        for (MaintainType e : enums) {
            if (e.code.equals(code)) {
                return e.text;
            }
        }
        return null;
    }
}
