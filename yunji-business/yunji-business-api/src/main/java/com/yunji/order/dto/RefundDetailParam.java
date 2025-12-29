package com.yunji.order.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/3/28 09:40
 * @description : TODO
 **/
@Data
@Builder
public class RefundDetailParam {
    private Long orderId;
    private String orderCode;
    private Long refundId;
    private String refundCode;
    List<Long> refundIds;
}
