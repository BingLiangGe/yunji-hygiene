package com.yunji.order.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.order.vo
 * @Title: PayoutVO
 * @Description: 提现申请信息
 * <p>
 * History:
 * Date						Version			Author			Summary
 * ========================================================================
 * 2024-04-22 09:44:42		V1.0			HuaAo		新建类
 */
@Data
public class PayoutCreateDTO implements Serializable {
    private static final long serialVersionUID = 2862238750068001553L;
    @ApiModelProperty("提现账号BelongId")
    private Long belongId;
    @ApiModelProperty("转账方式 1-微信支付 2-阿里支付")
    private Integer payMode;
    @ApiModelProperty("转账单号")
    private String transferNO;
    @ApiModelProperty("收款人名称")
    private String payee;
    @ApiModelProperty("收款人识别号 微信是openid 支付宝是手机号")
    private String payeeSign;
    @ApiModelProperty("转账金额")
    private BigDecimal transferAmount;

}