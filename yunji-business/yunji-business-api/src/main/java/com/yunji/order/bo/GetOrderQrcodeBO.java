package com.yunji.order.bo;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/17 18:10
 * @description : TODO
 **/
@Data
public class GetOrderQrcodeBO {
    private String qrCode;

    private Integer ordinal;

    private Long memberId;

    private Integer orderStatus;

    public GetOrderQrcodeBO(Long memberId, Integer orderStatus, Integer ordinal, String qrCode) {
        this.memberId = memberId;
        this.orderStatus = orderStatus;
        this.ordinal = ordinal;
        this.qrCode = qrCode;
    }
}
