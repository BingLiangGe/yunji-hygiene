package com.yunji.order.bo;

import lombok.Data;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2024/12/18 09:54
 * @description : TODO
 **/
@Data
public class ListDeliveryOrderBO {
    private Date time;
    private Integer orderStatus;
    private Integer sendProduct;

    public ListDeliveryOrderBO(Integer orderStatus, Integer sendProduct, Date time) {
        this.orderStatus = orderStatus;
        this.sendProduct = sendProduct;
        this.time = time;
    }
}
