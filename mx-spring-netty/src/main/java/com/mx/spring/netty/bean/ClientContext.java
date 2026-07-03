package com.mx.spring.netty.bean;

import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 客户端上下文，存储客户端标识和附加信息
 */
public class ClientContext {

    @Getter
    private final String clientId;
    private final Map<String, Object> extras;

    private ClientContext(Builder builder) {
        this.clientId = builder.clientId;
        this.extras = Collections.unmodifiableMap(new HashMap<>(builder.extras));
    }

    public Object getExtra(String key) {
        return extras.get(key);
    }

    public Map<String, Object> getAllExtras() {
        return extras;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String clientId;
        private final Map<String, Object> extras = new HashMap<>();

        public Builder clientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        public Builder putExtra(String key, Object value) {
            this.extras.put(key, value);
            return this;
        }

        public Builder putExtras(Map<String, Object> map) {
            if (map != null) {
                this.extras.putAll(map);
            }
            return this;
        }

        public ClientContext build() {
            if (clientId == null || clientId.trim().isEmpty()) {
                throw new IllegalArgumentException("clientId不能为空");
            }
            return new ClientContext(this);
        }
    }
}
