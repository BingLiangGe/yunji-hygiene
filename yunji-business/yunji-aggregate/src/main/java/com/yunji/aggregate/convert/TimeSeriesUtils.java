package com.yunji.aggregate.convert;

import com.yunji.aggregate.model.dto.analysis.StatisticsCommonParam;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.*;

/**
 * @author : peter-zhu
 * @date : 2025/4/29 11:15
 * @description : 用于填充时间序列数据中的空白日期（即某些日期没有数据库记录时，通过后端补充这些日期）。在前端无法处理空缺日期时，后端使用此工具。
 **/
public class TimeSeriesUtils {
    // 定义一个映射表，用于将 MongoDB 格式转换为 Java 格式的日期格式化字符串
    private static final Map<String, String> mongoToJavaFormatMap = new HashMap<>();
    private static final String HOUR = "H";  // 小时格式
    private static final String DAY = "d";   // 日格式
    private static final String MONTH = "M"; // 月格式
    private static final String YEAR = "y";  // 年格式

    // 静态代码块，用于初始化日期格式的映射
    static {
        mongoToJavaFormatMap.put("%Y", "yyyy"); // Mysql: 年 -> Java: 年
        mongoToJavaFormatMap.put("%m", "MM"); // Mysql: 月 -> Java: 月
        mongoToJavaFormatMap.put("%d", "dd"); // Mysql: 日 -> Java: 日
        mongoToJavaFormatMap.put("%H", "HH"); // Mysql: 小时 -> Java: 小时
    }

    /**
     * 将SQL格式的日期字符串转换为Java格式的日期字符串。
     * 例如，%Y -> yyyy, %m -> MM 等。
     *
     * @param sqlFormat SQL中使用的日期格式
     * @return 转换后的Java日期格式
     */
    public static String convertSqlFormatToJavaFormat(String sqlFormat) {
        for (Map.Entry<String, String> entry : mongoToJavaFormatMap.entrySet()) {
            // 替换SQL格式中的日期标记为Java格式
            sqlFormat = sqlFormat.replace(entry.getKey(), entry.getValue());
        }
        return sqlFormat;
    }

    /**
     * 填充时间序列中的缺失日期。根据给定的起始时间、结束时间和日期格式，
     * 如果时间序列数据缺少某些日期，则会补充这些日期。
     *
     * @param original 原始时间序列数据，可能包含时间点，但某些时间点可能没有数据
     * @param param 用于提供时间范围和日期格式等信息的统计参数
     * @param createEmpty 用于创建缺失日期数据的函数（生成空的时间序列数据项）
     * @param <T> 时间序列数据的类型，必须实现 `ITimeSeriesFill` 接口
     * @return 填充后的时间序列数据列表
     */
    public static <T extends ITimeSeriesFill> List<T> fillMissingDate(
            List<T> original, StatisticsCommonParam param, Supplier<T> createEmpty) {
        // 检查输入参数是否合法
        if (original == null || original.isEmpty() || param.getStartTime() == null || param.getEndTime() == null
                || !StringUtils.hasText(param.getSqlDateFormat())) {
            return original; // 如果输入无效，直接返回原始数据
        }
        // 调用实际的填充方法，传递转换后的日期格式
        return fillMissingDate(original, param.getStartTime().atStartOfDay(), param.getEndTime().atStartOfDay(),
                convertSqlFormatToJavaFormat(param.getSqlDateFormat()), createEmpty);
    }

    /**
     * 填充时间序列中的缺失日期。该方法会检查给定的时间范围（从start到end），并在原始数据中缺失的时间点插入空的数据。
     *
     * @param original 原始时间序列数据
     * @param start 起始时间
     * @param end 结束时间
     * @param timeFormat 时间格式，决定了时间序列的粒度（如小时、天、月等）
     * @param createEmpty 用于创建缺失数据项的函数
     * @param <T> 时间序列数据的类型，必须实现 `ITimeSeriesFill` 接口
     * @return 填充后的时间序列数据列表
     */
    public static <T extends ITimeSeriesFill> List<T> fillMissingDate(List<T> original, LocalDateTime start, LocalDateTime end,
                                                                      String timeFormat, Supplier<T> createEmpty) {
        // 获取当前时间，如果结束时间在当前时间之后，则将结束时间设置为当前时间
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(end))
            end = plusByFormat(now, timeFormat);  // 使用当前时间填充结束时间（如果结束时间超过当前时间）

        // 计算开始时间和结束时间之间的时间差
        Duration diff = Duration.between(start, end);

        // 如果时间格式包含小时并且时间跨度超过一天，则不进行补充
        if (timeFormat.contains(HOUR) && diff.toHours() > 24)
            return original;

        // 如果原始数据为空，返回空列表
        if (original == null || original.isEmpty()) {
            return Collections.emptyList();
        }

        // 格式化时间
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(timeFormat);

        // 将原始数据按照时间点分组，时间点为键
        Map<String, T> map = original.stream()
                .collect(Collectors.toMap(T::getTimeStr, item -> item, (a, b) -> a));

        // 创建时间点的列表
        List<String> timePoints = new ArrayList<>();
        LocalDateTime cursor = start;
        while (!cursor.isAfter(end)) {
            // 格式化并添加时间点
            timePoints.add(cursor.format(formatter));
            cursor = plusByFormat(cursor, timeFormat);  // 根据时间粒度增加时间
        }

        // 准备返回的结果列表
        List<T> result = new ArrayList<>();
        for (String time : timePoints) {
            if (map.containsKey(time)) {
                result.add(map.get(time));  // 如果原数据中有该时间点的数据，添加该数据
            } else {
                // 如果原数据中没有该时间点的数据，创建空数据并添加
                T empty = createEmpty.get();
                empty.setTimeStr(time);  // 设置时间字符串
                result.add(empty);
            }
        }

        // 移除最后一个元素，避免超出时间范围
        result.remove((result.size() - 1));
        return result;
    }

    /**
     * 根据时间格式（小时、天、月、年等）增加时间。
     *
     * @param time 原始时间
     * @param format 时间格式，决定了如何增加时间（小时、天、月或年）
     * @return 增加后的时间
     */
    private static LocalDateTime plusByFormat(LocalDateTime time, String format) {
        // 根据格式增加时间
        if (format.contains(HOUR)) {
            return time.plusHours(1);  // 增加1小时
        } else if (format.contains(DAY)) {
            return time.plusDays(1);  // 增加1天
        } else if (format.contains(MONTH)) {
            return time.plusMonths(1);  // 增加1个月
        } else if (format.contains(YEAR)) {
            return time.plusYears(1);  // 增加1年
        }
        // 如果无法识别的时间粒度，抛出异常
        throw new IllegalArgumentException("无法识别的时间粒度: " + format);
    }
}
