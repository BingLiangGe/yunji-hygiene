package com.yunji.coupon.bo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/10/25 15:26
 * @description : TODO
 **/
@Data
@AllArgsConstructor
public class CouponReceiveTimesBO {
    private Long userId;
    private Long couponTmplId;
    private boolean day;
}
