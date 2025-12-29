package com.yunji.common.enums.business;

/**
 * @author : peter-zhu
 * @date : 2025/11/21 16:39
 * @description : 用户类型枚举
 **/

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserTypeEnum {
    GUEST(0, "游客"),
    NEW(1, "新用户"),
    OLD(2, "老用户");

    private final int code;
    private final String label;

    public static UserTypeEnum of(Integer code) {
        if (code == null) return null;
        for (UserTypeEnum e : values()) {
            if (e.code == code) return e;
        }
        throw new IllegalArgumentException("unknown userType: " + code);
    }
}