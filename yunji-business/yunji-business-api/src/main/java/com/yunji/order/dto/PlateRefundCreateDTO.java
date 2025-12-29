package com.yunji.order.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * @author : peter-zhu
 * @date : 2025/3/27 17:54
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class PlateRefundCreateDTO extends RefundCreateDTO {
    @ApiModelProperty("是否返回库存 0 不返回 1 返回")
    @NotNull(message = "是否返回库存不能为空")
    private Integer auditBackStock;
}
