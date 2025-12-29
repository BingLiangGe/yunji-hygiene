package com.yunji.common.trade.entity.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatTransferSelectResponse {
    @JsonProperty("mch_id")
    private String mchId;
    @ApiModelProperty("商户订单号")
    @JsonProperty("out_bill_no")
    private String outBillNo;
    @ApiModelProperty("微信转账订单号")
    @JsonProperty("transfer_bill_no")
    private String transferBillNo;
    @JsonProperty("appid")
    private String appid;
    @ApiModelProperty("转账状态 ACCEPTED,PROCESSING,WAIT_USER_CONFIRM,TRANSFERING,SUCCESS,FAIL,CANCELING,CANCELLED")
    @JsonProperty("state")
    private String state;
    @ApiModelProperty("转账金额")
    @JsonProperty("transfer_amount")
    private String transferAmount;
    @JsonProperty("transfer_remark")
    private String transferRemark;
    @JsonProperty("fail_reason")
    private String failReason;
    @JsonProperty("openid")
    private String openid;
    @JsonProperty("user_name")
    private String userName;
    @JsonProperty("create_time")
    private String createTime;
    @JsonProperty("update_time")
    private String updateTime;

}
