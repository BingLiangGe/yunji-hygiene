package com.yunji.common.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class NoticeBadgeStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;


    @ApiModelProperty(value = "缺货类未读总数（聚合 {0,5,6,8}）", example = "12")
    private Long stockOutTotal;


    @ApiModelProperty(value = "异常类未读总数（聚合 {4}）", example = "3")
    private Long exceptionTotal;

    @ApiModelProperty(value = "低电类未读总数（聚合 {7}）", example = "5")
    private Long lowPowerTotal;
}
