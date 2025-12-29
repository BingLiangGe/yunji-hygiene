package com.yunji.coupon.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @author : peter-zhu
 * @date : 2024/10/26 13:40
 * @description : TODO
 **/
@Data
public class CouponListDTO {
    @ApiModelProperty(value = "状态 : 0 未使用 1 已使用 -1已撤回 -2 已失效")
    private Set<Integer> statusList;
    private Long userId;
}
