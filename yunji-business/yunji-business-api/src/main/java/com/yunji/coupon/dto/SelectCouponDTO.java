package com.yunji.coupon.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author : peter-zhu
 * @date : 2024/11/12 16:27
 * @description : TODO
 **/
@Data
public class SelectCouponDTO {
    //    @ApiModelProperty("售卖柜id")
//    @NotNull(message = "售卖柜不能为空")
//    private Long cabinetId;
//    @ApiModelProperty("格子号")
//    @NotNull(message = "格子号不能为空")
//    private Integer ordinal;
//    @ApiModelProperty("网点id")
//    @NotNull(message = "网点不能为空")
//    private Long siteId;
    @ApiModelProperty("优惠券ID")
    @NotNull(message = "优惠券ID不能为null")
    private Long couponId;
//    @Max(100)
//    @Min(1)
//    @ApiModelProperty("商品数量")
//    @NotNull(message = "商品数量不能为空")
//    private Integer productNums;
}
