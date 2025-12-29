package com.yunji.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author ; peter-zhu
 * @date ; 2024/12/19 11;32
 * @description ; TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class PayoutPageDTO extends PageDTO {
    private String createName;
    private String phone;
    private Integer applyStatus;
    private String payoutCode;
    @ApiModelProperty("提现账户 支付宝就是手机号  微信就是openID")
    private String payoutAccount;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private String channel;
    @ApiModelProperty("创建开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate createTimeS;
    @ApiModelProperty("创建结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate createTimeE;
    @ApiModelProperty("代理 网点 员工账户类型")
    private String accountType;
    @ApiModelProperty("代理 网点 员工账户")
    private String accountName;
    @ApiModelProperty(hidden = true)
    private Long currentUserId;
}
