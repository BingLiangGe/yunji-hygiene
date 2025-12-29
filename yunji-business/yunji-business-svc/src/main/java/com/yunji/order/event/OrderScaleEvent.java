package com.yunji.order.event;

import com.yunji.order.domain.OrderDO;
import lombok.Data;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2025/3/22 16:58
 * @description : TODO
 **/
@Data
public class OrderScaleEvent {
    private OrderDO orderDO;
    private Date payTime;
    private String payCode;

    public OrderScaleEvent(OrderDO orderDO, String payCode, Date payTime) {
        this.orderDO = orderDO;
        this.payCode = payCode;
        this.payTime = payTime;
    }
}
