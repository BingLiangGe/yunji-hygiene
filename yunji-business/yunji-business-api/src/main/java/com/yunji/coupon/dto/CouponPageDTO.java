package com.yunji.coupon.dto;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * @author : peter-zhu
 * @date : 2024/10/26 16:05
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class CouponPageDTO extends PageDTO {
    @ApiModelProperty(value = "状态 : 0 未使用 1 已使用 -1已撤回 -2 已失效")
    private Set<Integer> statusList;
    @ApiModelProperty("优惠券模板id")
    private Long couponTmplId;
}
