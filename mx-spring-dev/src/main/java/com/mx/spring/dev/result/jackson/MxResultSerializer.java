package com.mx.spring.dev.result.jackson;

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
        Map<String, Object> attrs = value.attrs();
        if (attrs != null) {
            for (Map.Entry<String, Object> entry : attrs.entrySet()) {
                String key = entry.getKey();
                Object attrValue = entry.getValue();
                // 跳过保留字段与 null 值，避免重复 key 与冗余输出
                if ("code".equals(key) || "msg".equals(key) || "data".equals(key) || attrValue == null) {
                    continue;
                }
                gen.writeFieldName(key);
                gen.writeObject(attrValue);
            }
        }
        gen.writeEndObject();
    }
}
