package com.yunji.common.model.vo;

/**
 * @author : peter-zhu
 * @date : 2025/11/28 20:39
 * @description : TODO
 **/

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

@Data
public class NoticeUnreadStatVO {

    @ApiModelProperty("每个 noticeType 的未读数量 (key=noticeType, value=count)")
    private Map<Integer, Long> perType;

    @ApiModelProperty("无货组(0/5/6/8)的未读合计")
    private Long stockOutTotal;

    @ApiModelProperty("是否显示“无货”小红点（stockOutTotal > 0）")
    private Boolean stockOutRedDot;

    @ApiModelProperty("是否显示“异常(4)”小红点（perType[4] > 0）")
    private Boolean exceptionRedDot;

    @ApiModelProperty("是否显示“低电(7)”小红点（perType[7] > 0）")
    private Boolean lowPowerRedDot;
}
