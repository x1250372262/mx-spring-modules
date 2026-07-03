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
        gen.writeStringField("msg", value.msg());

        Map<String, Object> attrs = value.attrs();
        if (attrs != null && !attrs.isEmpty()) {
            ObjectMapper writeMapper = mapper.copy();
            writeMapper.setSerializationInclusion(skipNull ? JsonInclude.Include.NON_NULL : JsonInclude.Include.ALWAYS);

            // data 提到顶层
            Object data = attrs.get("data");
            if (data != null || !skipNull) {
                gen.writeFieldName("data");
                writeMapper.writeValue(gen, data);
            }

            // 其余字段仍放在 attrs 下
            Map<String, Object> remainingAttrs = new java.util.LinkedHashMap<>(attrs);
            remainingAttrs.remove("data");
            if (!remainingAttrs.isEmpty()) {
                gen.writeFieldName("attrs");
                writeMapper.writeValue(gen, remainingAttrs);
            }
        }

        gen.writeEndObject();
    }

}
