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

    @Override
    public void serialize(MxResult value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        ObjectMapper mapper = (ObjectMapper) gen.getCodec();
        boolean skipNull = value.isSkipNull();

        gen.writeStartObject();

        gen.writeStringField("code", value.code());

        // msg: skipNull=true 时跳过 null
        if (value.msg() != null) {
            gen.writeStringField("msg", value.msg());
        } else if (!skipNull) {
            gen.writeNullField("msg");
        }

        // attrs: 跳过 null 时 copy 一份 mapper 配置 NON_NULL，保证 entity 内 null 字段不输出
        Map<String, Object> attrs = value.attrs();
        if (attrs != null && !attrs.isEmpty()) {
            gen.writeFieldName("attrs");
            if (skipNull) {
                mapper.copy()
                        .setSerializationInclusion(JsonInclude.Include.NON_NULL)
                        .writeValue(gen, attrs);
            } else {
                mapper.copy()
                        .setSerializationInclusion(JsonInclude.Include.ALWAYS)
                        .writeValue(gen, attrs);
            }
        }

        gen.writeEndObject();
    }

}
