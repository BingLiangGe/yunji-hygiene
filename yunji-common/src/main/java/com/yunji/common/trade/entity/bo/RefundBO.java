package com.yunji.common.trade.entity.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundBO {

    @ApiModelProperty("交易单号")
    private String tradeNo;
    @ApiModelProperty("退款单号")
    private String refundNo;
    @ApiModelProperty("交易总金额")
    private BigDecimal amount;
    @ApiModelProperty("退款金额")
    private BigDecimal refundAmount;
    @ApiModelProperty("退款模式 0-部分退款 1-全额退款")
    private Integer refundMode;
    @ApiModelProperty("退款备注")
    private String refundRemark;

}
