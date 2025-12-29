package com.yunji.common.utils;

import junit.framework.TestCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;
import java.util.Date;

public class TimeUtilsTest extends TestCase {
    private static final Logger logs = LoggerFactory.getLogger(TimeUtilsTest.class);

    public void testParseZoneDate() {
        String payTime = "2023-11-11T14:01:20+08:00";
        Date date = TimeUtils.parseZoneDate(payTime);
        int i = TimeUtils.differentByMillisecond(date, new Date(), Calendar.YEAR);
        logs.info("转换时间:{}", i);
    }
}