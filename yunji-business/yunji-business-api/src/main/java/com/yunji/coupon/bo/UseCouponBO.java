package com.yunji.coupon.bo;

import com.yunji.coupon.doamin.CouponOrderDO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/10/28 20:06
 * @description : TODO
 **/
@AllArgsConstructor
@Data
public class UseCouponBO {
    private CouponOrderDO domain;
    private ModifyCouponStatusBO status;
    private BigDecimal amt;
}
