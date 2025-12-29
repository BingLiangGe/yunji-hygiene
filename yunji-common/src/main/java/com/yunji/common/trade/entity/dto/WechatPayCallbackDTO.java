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
public class WechatPayCallbackDTO {

    @ApiModelProperty("交易单号")
    @JsonProperty("out_trade_no")
    private String tradeNo;
    @ApiModelProperty("交易类型")
    @JsonProperty("trade_type")
    private String tradeType;
    @ApiModelProperty("第三方流水号")
    @JsonProperty("transaction_id")
    private String transactionId;
    @ApiModelProperty("交易状态")
    @JsonProperty("trade_state")
    private String tradeStatus;
    @JsonProperty("success_time")
    private String successTime;

}
