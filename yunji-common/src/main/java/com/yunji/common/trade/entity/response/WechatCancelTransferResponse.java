package com.yunji.common.trade.entity.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatCancelTransferResponse {

    @JsonProperty("out_bill_no")
    private String outBillNo;
    @JsonProperty("transfer_bill_no")
    private String transferBillNo;
    @JsonProperty("state")
    private String state;
    @JsonProperty("update_time")
    private String updateTime;

}
