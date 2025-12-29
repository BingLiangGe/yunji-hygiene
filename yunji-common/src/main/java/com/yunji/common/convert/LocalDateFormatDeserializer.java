package com.yunji.common.convert;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * @author : peter-zhu
 * @date : 2025/4/24 13:18
 * @description : TODO
 **/
public class LocalDateFormatDeserializer extends JsonDeserializer<LocalDate> {
    private static final DateTimeFormatter HH_MM_SS = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    //private static final String DAY_SUFFIX = " 00:00:00";
    private static final String MONTH_SUFFIX = "-01";
    private static final String YEAR_SUFFIX = "-01-01";

    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext context) throws IOException {
        String value = p.getText();
        if (!StringUtils.hasText(value))
            return null;
        if (isMonth(value))
            value = value + MONTH_SUFFIX;
        else if (isYear(value))
            value = value + YEAR_SUFFIX;
        return LocalDate.parse(value, HH_MM_SS);
    }

    public static boolean isYear(String date) {
        return date.length() == 4;
    }

    public static boolean isMonth(String date) {
        return date.length() == 7;
    }

    public static boolean isDay(String date) {
        return date.length() == 10;
    }
}
