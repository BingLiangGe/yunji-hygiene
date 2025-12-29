package com.yunji.coupon.enums;

import lombok.Getter;

/**
 * @author : peter-zhu
 * @date : 2024/10/25 20:53
 * @description : TODO
 **/
@Getter
public enum ValidTimeTypeEnum {
    REGULAR(1, "固定类型"),
    NOW(2, "领取当日起");
    private final Integer code;
    private final String desc;

    ValidTimeTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
