package com.yunji.coupon.enums;

import com.yunji.common.base.BaseEnum;
import lombok.Getter;

/**
 * @author : peter-zhu
 * @date : 2024/12/21 18:08
 * @description : TODO
 **/
@Getter
public enum CouponSiteScopeEnum implements BaseEnum<Integer> {
    ALL(1, "所有网点"),
    SCOPE(2, "指定网点"),
    EXCLUDE_SCOPE(3, "排除网点");
    private final Integer code;
    private final String value;

    CouponSiteScopeEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }
}
