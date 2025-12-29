package com.yunji.coupon.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : peter-zhu
 * @date : 2024/10/26 09:15
 * @description : TODO
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CouponRunningTmplBO {
    private String triggerDic;
    private Integer triggerType;
}
