package com.yunji.common.trade.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class WechatRefundCallbackDTO {

    @ApiModelProperty("退款订单号")
    @JsonProperty("out_trade_no")
    private String outTradeNo;
    @ApiModelProperty("退款商家单号")
    @JsonProperty("out_refund_no")
    private String outRefundNo;
    @ApiModelProperty("第三方流水号")
    @JsonProperty("transaction_id")
    private String transactionId;
    @ApiModelProperty("退款状态")
    @JsonProperty("refund_status")
    private String refundStatus;
    @JsonProperty("success_time")
    private String successTime;

}
