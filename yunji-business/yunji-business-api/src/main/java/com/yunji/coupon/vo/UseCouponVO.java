package com.yunji.coupon.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/10/29 16:55
 * @description : TODO
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UseCouponVO {
    @ApiModelProperty("可用的优惠券列表")
    private List<CouponVO> availableList;
    @ApiModelProperty("不可用优惠券列表")
    private List<CouponVO> unAvailableList;
}
