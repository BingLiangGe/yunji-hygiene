package com.yunji.order.bo;

import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/18 18:02
 * @description : TODO
 **/
@Data
public class GetOrderRefundBO {
    private Long orderId;
    private List<Integer> statusList;

    public GetOrderRefundBO(Long orderId, List<Integer> statusList) {
        this.orderId = orderId;
        this.statusList = statusList;
    }
}
