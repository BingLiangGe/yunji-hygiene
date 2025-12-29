package com.yunji.system.convert;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.yunji.system.context.SystemContext;

import java.io.IOException;

public class MaskPhone extends JsonSerializer<String> {
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (!SystemContext.isAdmin())
            gen.writeString(value.substring(0, 3) + "****" + value.substring(7));
        else
            gen.writeString(value);
    }
}
