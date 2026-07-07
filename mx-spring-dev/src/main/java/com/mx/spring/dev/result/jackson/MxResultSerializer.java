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
    private volatile ObjectMapper includeNullMapper;

    @Override
    public void serialize(MxResult value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        boolean skipNull = value.isSkipNull();

        gen.writeStartObject();

        gen.writeStringField("code", value.code());
        gen.writeStringField("msg", value.msg());

        Map<String, Object> attrs = value.attrs();
        if (attrs != null && !attrs.isEmpty()) {
            ObjectMapper writeMapper = findMapper(skipNull, gen);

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

    private ObjectMapper findMapper(boolean skipNull, JsonGenerator gen) {
        ObjectMapper current = (ObjectMapper) gen.getCodec();
        // 同一个 ObjectMapper 实例复用 copy，只在首次或 mapper 变更时复制
        if (current != baseMapper) {
            baseMapper = current;
            includeNullMapper = current.copy().setSerializationInclusion(JsonInclude.Include.ALWAYS);
            skipNullMapper = current.copy().setSerializationInclusion(JsonInclude.Include.NON_NULL);
        }
        return skipNull ? skipNullMapper : includeNullMapper;
    }

}
