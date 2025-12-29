package com.yunji.base.enums;

import java.util.Objects;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.user.enums
 * @FileName SwitchStatus.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-20 10:44:31
 * @Description 开关状态
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-08-20 10:44:31		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public enum SwitchStatus {

    DISABLE(0, "禁用"),
    ENABLED(1, "启用");

    private final Integer code;

    private final String text;

    SwitchStatus(Integer code, String text) {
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
        SwitchStatus[] enums = SwitchStatus.values();
        for (SwitchStatus e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}
