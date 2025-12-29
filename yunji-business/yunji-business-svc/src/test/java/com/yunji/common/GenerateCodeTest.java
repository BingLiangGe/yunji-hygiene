package com.yunji.common;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;

/**
 * @author : peter-zhu
 * @date : 2024/12/23 16:00
 * @description : TODO
 **/
public class GenerateCodeTest {


    public static String generateUniqueId() {
        // 获取当前时间
        String currentDate = DateUtil.format(DateUtil.date(), DatePattern.PURE_DATE_FORMAT); // 格式：yyyyMMdd
        String currentTime = DateUtil.format(DateUtil.date(), DatePattern.PURE_TIME_PATTERN); // 格式：HHmmss
        // 拼接WDD + 日期 + 时间 + 随机数字
        return "WDD" + currentDate + currentTime;
    }

    public static void main(String[] args) {
        String uniqueId = generateUniqueId();
        System.out.println(uniqueId);  // 输出示例: WDD231205 143257 99
        long number1 = 5;
        long number2 = 422;
        String formatted1 = String.format("%02d", number1);  // 输出 "05"
        String formatted2 = String.format("%02d", number2);  // 输出 "42"
        System.out.println(formatted1);  // 输出 "05"
        System.out.println(formatted2);  // 输出 "42"
    }
}
