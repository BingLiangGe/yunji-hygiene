package com.yunji.common.utils;

/**
 * 处理并记录日志文件
 *
 * @author yunji
 */
public class LogsUtils {
    public static String getBlock(Object msg) {
        if (msg == null) {
            msg = "";
        }
        return "[" + msg.toString() + "]";
    }
}
