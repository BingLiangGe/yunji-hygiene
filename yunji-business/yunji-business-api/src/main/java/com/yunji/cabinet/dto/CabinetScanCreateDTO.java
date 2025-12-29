package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author : peter-zhu
 * @date : 2024/12/23 19:23
 * @description : TODO
 **/
@Data
public class CabinetScanCreateDTO {
    @NotBlank(message = "扫描码不能为空")
    @ApiModelProperty(value = "扫描唯一code", required = true, example = "scanCode")
    private String scanCode;

    @NotNull(message = "操作类型不能为null")
    @ApiModelProperty(value = "传0代表离线 下单次数传1 查看商品传2", required = true, example = "1")
    private Integer actionType;

    @NotNull(message = "二维码不能为null")
    @ApiModelProperty(value = "二维码", required = true, example = "1")
    private String qrCode;

    @ApiModelProperty(value = "商品id")
    private Long productId;

    @ApiModelProperty(value = "订单id", example = "1")
    private Long orderId;



}
