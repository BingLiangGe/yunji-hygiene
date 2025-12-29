package com.yunji.common.utils;

public final class OrderUtil {

    private OrderUtil() {}

    /** 0=ASC 1=DESC */
    public static boolean isAsc(Integer orderFlag) {
        return orderFlag != null && orderFlag == 0;
    }

    public static boolean isDesc(Integer orderFlag) {
        return orderFlag != null && orderFlag == 1;
    }

    public static boolean hasOrder(Integer orderFlag) {
        return orderFlag != null && (orderFlag == 0 || orderFlag == 1);
    }
}
