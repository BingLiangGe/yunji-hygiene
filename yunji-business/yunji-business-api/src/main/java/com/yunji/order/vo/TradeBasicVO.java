package com.yunji.order.vo;

/**
 * @author : peter-zhu
 * @date : 2025/11/25 16:20
 * @description : TODO
 **/

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/** 仅匹配 SELECT 中的 10 个字段 */
@Data
public class TradeBasicVO {

    @ApiModelProperty("账户类型")
    private String accountType;

    @ApiModelProperty("账户名称")
    private String accountName;
}



