package com.yunji.common.utils;

import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import org.apache.commons.lang3.StringUtils;

/**
 * @author : peter-zhu
 * @date : 2025/08/16 15:25
 * @description : TODO
 **/
public class ImeiUtil {
    // 计算 IMEI 校验码的函数
    public static int calculateCheckDigit(String imeiWithoutCheckDigit) {
        // 校验输入是否合法
        if (imeiWithoutCheckDigit == null || imeiWithoutCheckDigit.length() != 14) {
            throw new DeviceException(DeviceErrorEnum.CHECKED_202505, imeiWithoutCheckDigit);
        }
        int sum = 0;
        // 从左到右遍历前14位数字
        for (int i = 0; i < imeiWithoutCheckDigit.length(); i++) {
            int digit = imeiWithoutCheckDigit.charAt(i) - '0'; // 将字符转换为数字
            // 如果是偶数位（0-based），乘以2
            if (i % 2 != 0) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9; // 如果结果大于9，则各位相加
                }
            }
            sum += digit;
        }
        return (10 - (sum % 10)) % 10;
    }

    public static void validateImei(String imei) {
        if (StringUtils.isEmpty(imei) || imei.length() != 15)
            throw new DeviceException(DeviceErrorEnum.CHECKED_202505, imei);
        String imei14 = imei.substring(0, 14);
        int checkDigit = calculateCheckDigit(imei14);
        String fullImei = imei14 + checkDigit;
        if (!fullImei.equals(imei))
            throw new DeviceException(DeviceErrorEnum.CHECKED_202505, imei);
    }
}
