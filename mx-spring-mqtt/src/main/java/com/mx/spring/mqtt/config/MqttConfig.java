package com.mx.spring.mqtt.config;

import cn.hutool.core.util.StrUtil;
import lombok.Builder;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: MQTT 配置属性，前缀 {@code mx.mqtt}。
 */
@Data
@Component
@ConfigurationProperties(prefix = "mx.mqtt")
public class MqttConfig {

    /**
     * 是否在启动后自动连接所有客户端
     */
    private boolean autoInit = false;

    /**
     * 客户端名称，多个用 | 分隔
     */
    private String name = "default";

    /**
     * 客户端配置，key 为客户端名称
     */
    private Map<String, ClientConfig> clients = new HashMap<>();

    // ──────── 客户端配置 ────────

    @Data
    @Builder
    public static class ClientConfig {
        /**
         * 连接地址
         */
        private String url;
        /**
         * 客户端ID，支持 {time} 和 {uuid} 占位符
         */
        private String clientId;
        /**
         * 用户名
         */
        private String username;
        /**
         * 密码
         */
        private String password;
        /**
         * 自定义回调全限定类名
         */
        private String callbackClass;
        /**
         * 是否清理 session，false 时可接收离线消息
         */
        private boolean cleanSession = true;
        /**
         * 是否手动确认消息
         */
        private boolean manualAcks;
        /**
         * 连接超时（秒）
         */
        private int connectionTimeout = 30;
        /**
         * 心跳间隔（秒）
         */
        private int keepAliveInterval = 60;
        /**
         * 最大空中消息数
         */
        private int maxInflight = 10;
        /**
         * MQTT 版本：3.1、3.1.1
         */
        private String version = "3.1.1";
        /**
         * 是否由 Paho 自动重连
         */
        private boolean automaticReconnection;
        /**
         * 重连最大延迟（毫秒）
         */
        private int reconnectDelay = 128000;
        /**
         * 持久化存储目录，不设置则内存模式
         */
        private String storageDir;
        /**
         * SSL 配置
         */
        private SslConfig ssl = new SslConfig();
        /**
         * 遗嘱消息配置
         */
        private WillConfig will = new WillConfig();

        public String buildClientId() {
            String id = this.clientId;
            if (StrUtil.isBlank(id)) {
                return "mqttClientId-" + UUID.randomUUID();
            }
            if (id.contains("{time}")) {
                id = id.replace("{time}", String.valueOf(System.currentTimeMillis()));
            }
            if (id.contains("{uuid}")) {
                id = id.replace("{uuid}", UUID.randomUUID().toString());
            }
            return id;
        }

        public boolean isSslEnabled() {
            return ssl != null && ssl.isEnabled();
        }

        public boolean isWillEnabled() {
            return will != null && will.isEnabled();
        }
    }

    // ──────── SSL 配置 ────────

    @Data
    public static class SslConfig {
        private boolean enabled;
        private String truststore;
        private String truststorePassword;
        private String truststoreType = "JKS";
        private String keystore;
        private String keystorePassword;
        private String keystoreType = "JKS";
        private String protocol = "TLSv1.2";
    }

    // ──────── 遗嘱消息配置 ────────

    @Data
    public static class WillConfig {
        private boolean enabled;
        private String topic;
        private String payload;
        private int qos;
        private boolean retained;
    }
}
