package com.yunji.coupon.bo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/10/28 17:35
 * @description : TODO
 **/
@Data
@AllArgsConstructor
public class CouponAmtBO {
    private Long couponId;
    private BigDecimal couponAmount;
}
