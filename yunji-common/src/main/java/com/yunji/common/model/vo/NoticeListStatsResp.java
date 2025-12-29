package com.yunji.common.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class NoticeListStatsResp {
    @ApiModelProperty("列表记录")
    private List<NoticeVO> records;

    @ApiModelProperty("总条数")
    private long total;

    @ApiModelProperty("当前页码")
    private int pageNum;

    @ApiModelProperty("每页大小")
    private int pageSize;

    @ApiModelProperty("每个noticeType 的未读数量")
    private Map<String, Long> perType;

    @ApiModelProperty("每次请求所有未读无货组(0/5/6/8)未读总数")
    private long stockOutTotal;

    @ApiModelProperty("每次所有异常(4)未读总数")
    private long exceptionTotal;

    @ApiModelProperty("每次所有低电(7)未读总数")
    private long lowPowerTotal;

    @ApiModelProperty("无货小红点(有未读即显示小红点,后台自动返回true或false)")
    private boolean stockOutRedDot;

    @ApiModelProperty("异常小红点(有未读即显示小红点后台自动返回true或false)")
    private boolean exceptionRedDot;

    @ApiModelProperty("低电小红点(有未读即显示小红点后台自动返回true或false)")
    private boolean lowPowerRedDot;
}
