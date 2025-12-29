package com.yunji.common.trade.entity.response;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@NotNull
@AllArgsConstructor
public class WechatTransferResponse {

    @SerializedName("out_bill_no")
    private String outBillNo;
    @SerializedName("transfer_bill_no")
    private String transferBillNo;
    @SerializedName("create_time")
    private String createTime;
    @SerializedName("state")
    private String state;
    @SerializedName("package_info")
    private String packageInfo;

}
