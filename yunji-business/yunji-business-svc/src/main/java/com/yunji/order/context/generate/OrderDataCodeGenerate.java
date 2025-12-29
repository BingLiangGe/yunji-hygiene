package com.yunji.order.context.generate;

import cn.hutool.core.date.DateUtil;
import com.yunji.common.constant.PrefixConstant;

import static cn.hutool.core.date.DatePattern.PURE_DATE_PATTERN;

public class OrderDataCodeGenerate {

    public static String generateTransfer(String openId) {
        String currentTime = DateUtil.format(DateUtil.date(), PURE_DATE_PATTERN); // 格式：yyyyMMdd
        return PrefixConstant.OPENID_TRANSFER + openId + currentTime;
    }
}
