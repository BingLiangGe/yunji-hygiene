package com.yunji.aggregate.convert;

import com.yunji.aggregate.model.dto.analysis.StatisticsCommonParam;
import com.yunji.common.enums.business.TrendType;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;

/**
 * @author : peter-zhu
 * @date : 2024/12/16 16:08
 * @description : 将时间范围转换为统计所需的时间范围
 **/
public class AggregateConvert {

    /**
     * 根据趋势类型转换为对应的时间范围
     * @param trendType 趋势类型（最近七天、本月、上月、近半年）
     * @return 返回统计时间参数
     */
    public static StatisticsCommonParam convertTime(Integer trendType) {
        StatisticsCommonParam p = new StatisticsCommonParam();
        p.setTimeScopeType(3); // 默认设置为3，表示本月

        LocalDate beginDay = LocalDate.now(); // 默认起始时间为今天
        LocalDate closeDay = LocalDate.now(); // 默认结束时间为今天

        // 根据趋势类型设置起始和结束时间
        if (Objects.equals(TrendType.RECENT_SEVEN.getCode(), trendType)) {
            // 近七天
            beginDay = closeDay.plusDays(-6);
        } else if (Objects.equals(TrendType.THIS_MONTH.getCode(), trendType)) {
            // 本月
            beginDay = beginDay.with(TemporalAdjusters.firstDayOfMonth());
        } else if (Objects.equals(TrendType.LAST_MONTH.getCode(), trendType)) {
            // 上月
            beginDay = beginDay.minusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
            closeDay = closeDay.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
        } else {
            p.setTimeScopeType(2); // 近半年
            beginDay = beginDay.minusMonths(5).with(TemporalAdjusters.firstDayOfMonth());
        }

        // 设置时间范围
        p.setStartTime(beginDay);
        p.setEndTime(closeDay.plusDays(1)); // 结束时间加一天，表示结束当天的全天

        p.setExport(true); // 设置导出标志为true
        return p;
    }
}

