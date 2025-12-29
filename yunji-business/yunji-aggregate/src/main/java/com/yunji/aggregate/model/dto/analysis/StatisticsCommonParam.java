package com.yunji.aggregate.model.dto.analysis;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.yunji.common.base.PageDTO;
import com.yunji.common.convert.EndDateFormatDeserializer;
import com.yunji.common.convert.LocalDateFormatDeserializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * @author : peter-zhu
 * @date : 2024/12/27 13:51
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class StatisticsCommonParam extends PageDTO {

    public StatisticsCommonParam() {
        super(1, 10);
    }

    @JsonDeserialize(using = LocalDateFormatDeserializer.class)
    @ApiModelProperty(value = "开始时间 支持yyyy yyyy-MM yyyy-MM-dd")
    private LocalDate startTime;

    @JsonDeserialize(using = EndDateFormatDeserializer.class)
    @ApiModelProperty(value = "结束时间 支持yyyy yyyy-MM yyyy-MM-dd")
    private LocalDate endTime;

    @JsonDeserialize(using = LocalDateFormatDeserializer.class)
    @ApiModelProperty(value = "非区间日期  支持yyyy yyyy-MM yyyy-MM-dd")
    private LocalDate time;

    @ApiModelProperty(value = "前端自定义返回日期 %Y-%m-%d=年-月-日")
    private String sqlDateFormat;

    @ApiModelProperty(value = "1日(%Y-%m-%d) 2月(%Y-%m) 3简短月日(%m-%d) 4年(%Y) (默认日) 还没有你想要的？那可以自定义日期sqlDateFormat")
    private Integer timeScopeType = 1;


    public LocalDate getEndTime() {
        if (time != null) {
            if (this.timeScopeType == 2)
                return this.time.with(TemporalAdjusters.lastDayOfYear()).plusDays(1);
            else
                return this.time.with(TemporalAdjusters.lastDayOfMonth()).plusDays(1);
        }
        return endTime;
    }

    public LocalDate getStartTime() {
        if (time != null) {
            if (this.timeScopeType == 2)
                return this.time.with(TemporalAdjusters.firstDayOfYear());
            else
                return this.time.with(TemporalAdjusters.firstDayOfMonth());
        }
        return startTime;
    }

    public String getSqlDateFormat() {
        if (timeScopeType == 2) {
            return "%Y-%m";
        } else if (timeScopeType == 3) {
            return "%m-%d";
        } else if (timeScopeType == 4) {
            return "%Y";
        }
        return "%Y-%m-%d";
    }

}
