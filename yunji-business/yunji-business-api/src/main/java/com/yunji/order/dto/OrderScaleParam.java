package com.yunji.order.dto;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/3/31 19:17
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderScaleParam extends PageDTO {
//    @ApiModelProperty("账户类型 11 代理商 13 网点")
//    private List<String> accountTypeList;

    @ApiModelProperty("账户类型")
    private String accountType;

    @ApiModelProperty("账户名称")
    private String accountName;

    @ApiModelProperty("货柜名称")
    private String containerName;

    @ApiModelProperty("货柜名称")
    private String orderCode;
}
