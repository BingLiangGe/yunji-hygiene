package com.yunji.common.model.params;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.yunji.common.base.PageDTO;
import com.yunji.common.convert.EndDateFormatDeserializer;
import com.yunji.common.convert.LocalDateFormatDeserializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.List;

@Data
public class NoticeParams extends PageDTO {

    private Integer messageType;
    private String userType;
    private Long userId;
    private String noticeTitle;
    private String noticeContent;
    @ApiModelProperty("通知类型 0-补货提醒 1-售卖提醒 2-定价提醒 3-仓库预警 4-设备异常 5-无货提醒 6-缺货提醒 7-低电提醒 8-超三天未补货")
    private List<Integer> noticeType;
    @ApiModelProperty("忽略的通知类型 0-补货提醒 1-售卖提醒 2-定价提醒 3-仓库预警 4-设备异常 5-无货提醒 6-缺货提醒 7-低电提醒 8-超三天未补货")
    private List<Integer> ignoreNoticeTypes;
    @JsonDeserialize(using = LocalDateFormatDeserializer.class)
    @ApiModelProperty(value = "开始时间 支持yyyy yyyy-MM yyyy-MM-dd")
    private LocalDate startTime;
    @JsonDeserialize(using = EndDateFormatDeserializer.class)
    @ApiModelProperty(value = "结束时间 支持yyyy yyyy-MM yyyy-MM-dd")
    private LocalDate endTime;

}