package com.yunji.common.trade.entity.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlipayTransferSelectResponse {
    private String code;
    private String msg;
    @ApiModelProperty("支付宝转账订单号")
    @JsonProperty("order_id")
    private String orderId;
    @JsonProperty("inflow_settle_serial_no")
    private String inflowSettleSerialNo;
    @JsonProperty("out_biz_no")
    @ApiModelProperty("商户订单号")
    private String outBizNo;
    @JsonProperty("trans_amount")
    @ApiModelProperty("转账金额")
    private String transAmount;
    @ApiModelProperty("转账状态 SUCCESS,WAIT_PAY,CLOSED,FAIL,DEALING,REFUND")
    private String status;
    @JsonProperty("pay_date")
    private String payDate;
    @JsonProperty("sub_status")
    private String subStatus;
    @JsonProperty("arrival_time_end")
    private String arrivalTimeEnd;
    @JsonProperty("order_fee")
    private String orderFee;
    @JsonProperty("error_code")
    private String errorCode;
    @JsonProperty("fail_reason")
    private String failReason;
    @JsonProperty("sub_order_error_code")
    private String subOrderErrorCode;
    @JsonProperty("sub_order_fail_reason")
    private String subOrderFailReason;
    @JsonProperty("sub_order_status")
    private String subOrderStatus;
    @JsonProperty("settle_serial_no")
    private String settleSerialNo;
    @JsonProperty("receiver_open_id")
    private String receiverOpenId;
    @JsonProperty("receiver_user_id")
    private String receiverUserId;
    @JsonProperty("fail_inst_reason")
    private String failInstReason;
    @JsonProperty("fail_inst_name")
    private String failInstName;
    @JsonProperty("fail_inst_error_code")
    private String failInstErrorCode;
}
