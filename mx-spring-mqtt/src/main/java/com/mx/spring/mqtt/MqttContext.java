package com.mx.spring.mqtt;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: MQTT 事件上下文，携带客户端信息和扩展参数。
 */
@Getter
public class MqttContext {

    private final String clientId;
    private final String clientName;
    private final Map<String, Object> extras;

    private MqttContext(Builder builder) {
        this.clientId = builder.clientId;
        this.clientName = builder.clientName;
        this.extras = Collections.unmodifiableMap(new LinkedHashMap<>(builder.extras));
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String clientId;
        private String clientName;
        private final Map<String, Object> extras = new LinkedHashMap<>();

        public Builder clientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        public Builder clientName(String clientName) {
            this.clientName = clientName;
            return this;
        }

        public Builder putExtras(Map<String, Object> extras) {
            if (extras != null) {
                this.extras.putAll(extras);
            }
            return this;
        }

        public Builder putExtra(String key, Object value) {
            this.extras.put(key, value);
            return this;
        }

        public MqttContext build() {
            if (clientId == null || clientId.isEmpty()) {
                throw new IllegalArgumentException("clientId 不能为空");
            }
            if (clientName == null || clientName.isEmpty()) {
                throw new IllegalArgumentException("clientName 不能为空");
            }
            return new MqttContext(this);
        }
    }
}
