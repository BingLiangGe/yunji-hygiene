package com.yunji.common.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.utils.TimeUtils;
import lombok.Data;

import java.util.Date;

@Data
public class SysNoticeDTO {

    private String noticeTitle;
    private String noticeContent;
    private String noticeType;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTIme = TimeUtils.getNowDate();

}
