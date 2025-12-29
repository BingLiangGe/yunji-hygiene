package com.yunji.order.event;

import com.yunji.order.domain.OrderDO;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/3/17 16:56
 * @description : TODO
 **/
@Data
public class OrderCouponEvent {
    private OrderDO orderDO;
    private Long couponId;

    public OrderCouponEvent(Long couponId, OrderDO orderDO) {
        this.couponId = couponId;
        this.orderDO = orderDO;
    }
}
