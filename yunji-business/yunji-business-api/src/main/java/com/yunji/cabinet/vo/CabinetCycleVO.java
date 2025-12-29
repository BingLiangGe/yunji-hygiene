package com.yunji.cabinet.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2024/10/31 19:32
 * @description : TODO
 **/
@Data
public class CabinetCycleVO {

    @ApiModelProperty("货柜ID")
    private Long containerId;
    @ApiModelProperty("imei")
    private String chipImei;
    //    @ApiModelProperty(value = "时间", example = "2024-05-12 00:00:00 ~ 2024-05-16 12:00:00")
//    private String time;
//    @ApiModelProperty(value = "在线时长", example = "3天12小时")
//    private String sumTime;
    @ApiModelProperty("开始时间")
    private Date startTime;
    @ApiModelProperty("结束时间")
    private Date endTime;
}
