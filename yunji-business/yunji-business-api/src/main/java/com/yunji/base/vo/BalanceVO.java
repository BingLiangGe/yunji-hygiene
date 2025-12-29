package com.yunji.base.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunji.common.convert.DecimalLeftTwo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/6/26 17:30
 * @description : TODO
 **/
@Data
public class BalanceVO {
    private Long belongId;

    @ApiModelProperty(value = "所属类型(00:平台;11:代理;13:网点)")
    private String accountType;

    @ApiModelProperty(value = "所属类型描述")
    private String accountTypeDesc;

    @ApiModelProperty(value = "账户名称")
    private String accountName;

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty(value = "账户余额/可用余额")
    private BigDecimal remainAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty(value = "冻结金额")
    private BigDecimal frozenAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty(value = "提现收益/已提现")
    private BigDecimal cashAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty(value = "累计收益")
    private BigDecimal earnAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @ApiModelProperty(value = "退款金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "分润比例")
    private BigDecimal scaleRatio;

    @ApiModelProperty(value = "自定义价格(0:关闭;1:开启 默认0)")
    private Integer customPrice;

    public BigDecimal getEarnAmount() {
        return this.earnAmount.subtract(this.refundAmount);
    }
}
