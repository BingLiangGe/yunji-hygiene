package com.yunji.order.business.remote;

import com.yunji.common.utils.DecimalUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.order.business.remote
 * @FileName DecimalTest.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-19 15:23:28
 * @Description 小数测试
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-08-19 15:23:28		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public class DecimalTest {
    private static final Logger logs = LoggerFactory.getLogger(DecimalTest.class);

    public static void main(String[] args) {
        BigDecimal min = new BigDecimal(0);
        BigDecimal max = new BigDecimal(20);
        BigDecimal nums1 = new BigDecimal(21);
        boolean result1 = !DecimalUtils.less(nums1, min);
        boolean result2 = !DecimalUtils.more(nums1, max);
        logs.info("{} <= {}:{}", min, nums1, result1);
        logs.info("{} >= {}:{}", max, nums1, result2);
        logs.info("{} > {} 并且 {} < {}:{}", nums1, max, nums1, min, !(result1 && result2));
    }
}