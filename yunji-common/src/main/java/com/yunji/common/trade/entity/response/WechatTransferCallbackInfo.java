package com.yunji.common.trade.entity.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WechatTransferCallbackInfo {
    @JsonProperty("out_bill_no")
    private String outBillNo;
    @JsonProperty("transfer_bill_no")
    private String transferBillNo;
    private String state;
    @JsonProperty("mch_id")
    private String mchId;
    @JsonProperty("transfer_amount")
    private String transferAmount;
    private String openid;
    @JsonProperty("fail_reason")
    private String failReason;

    @Override
    public String toString() {
        return "WechatTransferCallbackInfo{" +
                "failReason='" + failReason + '\'' +
                ", outBillNo='" + outBillNo + '\'' +
                ", transferBillNo='" + transferBillNo + '\'' +
                ", state='" + state + '\'' +
                ", mchId='" + mchId + '\'' +
                ", transferAmount='" + transferAmount + '\'' +
                ", openid='" + openid + '\'' +
                '}';
    }
}
