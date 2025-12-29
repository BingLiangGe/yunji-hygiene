package com.yunji.coupon.bo;

import com.yunji.coupon.dto.OrderAmtDTO;
import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/3/18 13:52
 * @description : TODO
 **/
@Data
public class OrderAmtBO {
    private OrderAmtDTO orderAmt;
    private List<OrderAmtDTO> orderDetailsAmt;

    public OrderAmtBO(OrderAmtDTO orderAmt, List<OrderAmtDTO> orderDetailsAmt) {
        this.orderAmt = orderAmt;
        this.orderDetailsAmt = orderDetailsAmt;
    }
}
