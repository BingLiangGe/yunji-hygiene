package com.yunji.order.bo;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/17 19:48
 * @description : TODO
 **/
@Data
public class ListScaleOrderBO {
    private Date time;
    private Integer orderStatus;
    private Integer frozen;
    private List<String> orderCodes;

    public ListScaleOrderBO(Integer orderStatus, Integer frozen, Date time) {
        this.orderStatus = orderStatus;
        this.frozen = frozen;
        this.time = time;
    }
}
