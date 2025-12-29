package com.yunji.coupon.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author : peter-zhu
 * @date : 2025/1/3 10:56
 * @description : TODO
 **/
@Data
public class SystemReceiveDTO {
    @ApiModelProperty(value = "触发页面key")
    @NotBlank(message = "触发页面key不能为空")
    private String triggerDic;
    @ApiModelProperty(value = "二维码")
    @NotBlank(message = "二维码不能为空")
    private String qrCode;
}
