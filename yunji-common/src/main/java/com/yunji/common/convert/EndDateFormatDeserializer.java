package com.yunji.common.convert;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;

import java.io.IOException;
import java.time.LocalDate;

/**
 * @author : peter-zhu
 * @date : 2025/5/9 11:07
 * @description : TODO
 **/
public class EndDateFormatDeserializer extends LocalDateFormatDeserializer {
    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext context) throws IOException {
        LocalDate endDate = super.deserialize(p, context);
        if (endDate != null) {
            String value = p.getText();
            if (isDay(value))
                endDate = endDate.plusDays(1);
            else if (isMonth(value))
                endDate = endDate.plusMonths(1);
            else if (isYear(value))
                endDate = endDate.plusYears(1);
        }
        return endDate;
    }
}
