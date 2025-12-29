package com.yunji.coupon.dto;

import com.yunji.order.dto.OrderDetailDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/10/29 22:11
 * @description : TODO
 **/
@Data
public class OrderAndCouponDTO {
    @ApiModelProperty("售卖柜id")
    @NotNull(message = "售卖柜不能为空")
    private Long cabinetId;

//    @ApiModelProperty("格子号")
//    @NotNull(message = "格子号不能为空")
//    private Integer ordinal;

//    @ApiModelProperty("网点id")
//    @NotNull(message = "网点不能为空")
//    private Long siteId;

    @ApiModelProperty("订单明细")
    @NotNull(message = "订单明细不能为空")
    private List<OrderDetailDTO> orderDetails;

    @ApiModelProperty("优惠券id 1 作为订单金额计算接口 传了就算优惠券 不传就不算 2 作为最优优惠券接口就不用传了")
    private Long couponId;
}
