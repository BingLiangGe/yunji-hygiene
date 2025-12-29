package com.yunji.order.dto;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/3/26 14:35
 * @description : TODO
 **/
@Data
public class OrderDetailRefundDTO {
    private String orderCode;
    private Long orderDetailId;
    private Integer refundNums;
    private Integer applyStatus;
}
