package com.yunji.order.dto;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/7/19 18:23
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class BalancePageDTO extends PageDTO {
    @ApiModelProperty("账户名称")
    private String accountName;
    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("货柜数排序 0-正序 1-倒序")
    private Integer containerNumsOrder;

    @ApiModelProperty("分润比例排序 0-正序 1-倒序")
    private Integer scaleRatioOrder;

    @ApiModelProperty("钱包余额排序 0-正序 1-倒序")
    private Integer remainAmountOrder;

    @ApiModelProperty("冻结金额排序 0-正序 1-倒序")
    private Integer frozenAmountOrder;

    @ApiModelProperty("已提现金额排序 0-正序 1-倒序")
    private Integer cashAmountOrder;

    @ApiModelProperty("累计收益排序 0-正序 1-倒序")
    private Integer earnAmountOrder;
}
