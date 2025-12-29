package com.yunji.coupon.bo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/10/29 09:26
 * @description : TODO
 **/
@Data
@AllArgsConstructor
public class ModifyCouponStatusBO {
    private Long couponId;
    private Integer status;
    private Integer newStatus;
}
