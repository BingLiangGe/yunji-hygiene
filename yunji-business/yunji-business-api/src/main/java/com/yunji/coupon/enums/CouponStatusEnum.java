package com.yunji.coupon.enums;

import lombok.Getter;

/**
 * @author : peter-zhu
 * @date : 2024/10/26 13:59
 * @description : TODO
 **/
@Getter
public enum CouponStatusEnum {
    RECALL(-2, "已撤销"),
    INVALID(-1, "已失效"),
    UN_USED(0, "未使用"),
    USED(1, "已使用");
    private final Integer code;
    private final String desc;

    CouponStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static CouponStatusEnum getByCode(Integer code) {
        for (CouponStatusEnum enumObj : CouponStatusEnum.values()) {
            if (enumObj.getCode().equals(code)) {
                return enumObj;
            }
        }
        return null;
    }
}
