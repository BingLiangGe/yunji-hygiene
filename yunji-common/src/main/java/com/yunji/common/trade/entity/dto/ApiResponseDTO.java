package com.yunji.common.trade.entity.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class ApiResponseDTO {
    private boolean success;
    // 提现单号 订单号 退款单号
    private String tradeNo;
    //  第三方code
    private String apiCode;
    // 返回的时间 如果是支付就是支付时间 退款就是退款时间 还有其他种类
    private Date apiTime;
    // 错误消息 为空代表成功
    private String failReason;
    private String packageInfo;

    public ApiResponseDTO() {
    }

    public ApiResponseDTO(boolean success, String tradeNo, String apiCode, Date apiTime, String failReason) {
        this.apiCode = apiCode;
        this.apiTime = apiTime;
        this.failReason = failReason;
        this.success = success;
        this.tradeNo = tradeNo;
    }

    public ApiResponseDTO(boolean success, String tradeNo, String apiCode, Date apiTime, String failReason, String packageInfo) {
        this.apiCode = apiCode;
        this.apiTime = apiTime;
        this.failReason = failReason;
        this.packageInfo = packageInfo;
        this.success = success;
        this.tradeNo = tradeNo;
    }
}
