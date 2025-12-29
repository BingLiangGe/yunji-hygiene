package com.yunji.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class AmountAdjustUtil {

    private AmountAdjustUtil() {}

    /**
     * 规则：小数位数 > 3 才四舍五入到 2 位；否则原样返回。
     */
    public static BigDecimal roundTo2OnlyWhenScaleGt3(BigDecimal val) {
        if (val == null) {
            return null;
        }
        return val.scale() > 3 ? val.setScale(2, RoundingMode.HALF_UP) : val;
    }
}
