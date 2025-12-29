package com.yunji.storage.enums;

import java.util.Objects;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.enums
 * @Title: StockTakeResult
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-30 18:12:59      V1.0        HuaAo       新建类
 */

public enum StockTakeResult {

    EQUALITY(0, "情况相符"),
    MORE(1, "盘盈"),
    LESS(2, "盘亏");

    private final Integer code;
    private final String text;

    StockTakeResult(Integer code, String text) {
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
        StockTakeResult[] enums = StockTakeResult.values();
        for (StockTakeResult e : enums) {
            if (Objects.equals(e.code, code)) {
                return e.text;
            }
        }
        return null;
    }
}