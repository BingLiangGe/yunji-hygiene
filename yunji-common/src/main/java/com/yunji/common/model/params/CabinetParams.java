package com.yunji.common.model.params;

import java.io.Serializable;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.netty.domain
 * @FileName CabinetParams.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-07 19:18:48
 * @Description 请求参数
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-08-07 19:18:48		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public class CabinetParams implements Serializable {
    private static final long serialVersionUID = 2953390863849846148L;

    private Integer code;

    private String chip;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getChip() {
        return chip;
    }

    public void setChip(String chip) {
        this.chip = chip;
    }

    @Override
    public String toString() {
        return "CabinetParams{" + "code=" + code + ", chip='" + chip + '\'' + '}';
    }
}