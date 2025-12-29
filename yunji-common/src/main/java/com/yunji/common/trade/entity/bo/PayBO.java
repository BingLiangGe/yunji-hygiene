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
public class PayBO {

    @ApiModelProperty("交易号")
    private String tradeNo;
    @ApiModelProperty("商品名称")
    private String productName;
    @ApiModelProperty("商品金额")
    private BigDecimal amount;
    @ApiModelProperty("用户标识号")
    private String userSign;

}
