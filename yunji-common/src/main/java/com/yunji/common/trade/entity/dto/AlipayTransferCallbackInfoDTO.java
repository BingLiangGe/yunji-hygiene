package com.yunji.common.trade.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class AlipayTransferCallbackInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("biz_scene")
    public String bizScene;
    @JsonProperty("action_type")
    public String actionType;
    @JsonProperty("out_biz_no")
    public String outBizNo;
    @JsonProperty("order_id")
    public String payFundOrderId;
    @JsonProperty("status")
    public String status;
    @JsonProperty("trans_amount")
    public String transAmount;

    @Override
    public String toString() {
        return "AlipayTransferCallbackInfoDTO{" +
                "actionType='" + actionType + '\'' +
                ", bizScene='" + bizScene + '\'' +
                ", outBizNo='" + outBizNo + '\'' +
                ", payFundOrderId='" + payFundOrderId + '\'' +
                ", status='" + status + '\'' +
                ", transAmount='" + transAmount + '\'' +
                '}';
    }
}
