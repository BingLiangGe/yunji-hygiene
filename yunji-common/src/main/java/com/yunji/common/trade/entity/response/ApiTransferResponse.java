package com.yunji.common.trade.entity.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

@Builder
@Getter
@ToString
public class ApiTransferResponse {

    @ApiModelProperty("是否成功")
    private boolean success;

    @ApiModelProperty("是否进行中")
    private boolean processing;

    @ApiModelProperty("是否需要撤销操作")
    private boolean cancelAction;

    @ApiModelProperty("失败原因")
    private String failReason;

//    @ApiModelProperty("转账状态")
//    private String status;

    @ApiModelProperty("转账金额")
    private BigDecimal transferAmount;

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    @ApiModelProperty("API转账订单号")
    private String transferNo;

    @ApiModelProperty("转账时间")
    private Date transferTime;

    @ApiModelProperty("备注")
    private String remark;
}
