package com.mx.spring.dev.result.jackson;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.mx.spring.dev.result.MxResult;

import java.io.IOException;
import java.util.Map;

public class MxResultSerializer extends JsonSerializer<MxResult> {

    private volatile ObjectMapper baseMapper;
    private volatile ObjectMapper skipNullMapper;

    @Override
    public void serialize(MxResult value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject();

        gen.writeStringField("code", value.code());
        String msg = value.msg();
        if (msg != null) {
            gen.writeStringField("msg", msg);
        }
        Object data = value.data();
        if (data != null) {
            gen.writeFieldName("data");
            gen.writeObject(data);
        }
        gen.writeEndObject();
    }
}
