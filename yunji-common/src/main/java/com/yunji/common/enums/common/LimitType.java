package com.yunji.common.enums.common;

/**
 * 限流类型
 *
 * @author yunji
 */

public enum LimitType {
    /**
     * 默认策略全局限流
     */
    DEFAULT,

    /**
     * 根据请求者IP进行限流
     */
    IP
}
