package com.yunji.common.model.enums;

import com.yunji.common.utils.bean.BeanUtils;

import java.util.Objects;

public enum FeedbackStatus {
    WAIT_DEAL(0, "待处理"),
    ALREADY_DEAL(1, "已处理"),
    LAZY_DEAL(2, "搁置");
    private final Integer code;
    private final String text;

    FeedbackStatus(Integer code, String text) {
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
        FeedbackStatus[] enums = FeedbackStatus.values();
        for (FeedbackStatus e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}
