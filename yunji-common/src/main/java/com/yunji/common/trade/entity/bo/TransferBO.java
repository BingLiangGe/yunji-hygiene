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
public class TransferBO {

    @ApiModelProperty("转账方式 1-微信支付 2-阿里支付")
    private Integer payMode;
    @ApiModelProperty("转账单号")
    private String transferNO;
    //    @ApiModelProperty("转账付款人")
//    private String payer;
//    @ApiModelProperty("付款人识别号")
//    private String payerSign;
    @ApiModelProperty("收款人名称")
    private String payee;
    @ApiModelProperty("收款人识别号")
    private String payeeSign;
    @ApiModelProperty("转账金额")
    private BigDecimal transferAmount;
    @ApiModelProperty("转账数量")
    private Integer transferNums;
    @ApiModelProperty("转账备注")
    private String transferRemark;

}
