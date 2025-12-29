package com.yunji.common.model.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Map;

/** 未读汇总（仅低电/异常/无货） */
@Data
public class UnreadSummaryVO {
    @ApiModelProperty("未读总数")
    private Integer total;

    /** key = NoticeType(enum code)，value = count */
    @ApiModelProperty("按类型未读计数")
    private Map<Integer, Integer> byType;
}
