package com.yunji.order.event;

import com.yunji.order.domain.RefundDO;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2025/3/29 14:45
 * @description : TODO
 **/
@Data
@ToString
public class OrderRefundScaleEvent {
    private RefundDO refundDO;
    private Date refundTime;
    private String refundCode;

    public OrderRefundScaleEvent(RefundDO refundDO, String refundCode, Date refundTime) {
        this.refundCode = refundCode;
        this.refundDO = refundDO;
        this.refundTime = refundTime;
    }
}
