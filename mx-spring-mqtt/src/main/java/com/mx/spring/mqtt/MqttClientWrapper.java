package com.mx.spring.mqtt;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.mqtt.callback.DefaultMqttCallback;
import com.mx.spring.mqtt.callback.MqttCallbackAdapter;
import com.mx.spring.mqtt.config.MqttConfig;
import com.mx.spring.mqtt.enums.QosEnum;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.eclipse.paho.client.mqttv3.persist.MqttDefaultFilePersistence;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationContext;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.eclipse.paho.client.mqttv3.MqttConnectOptions.*;
import static org.eclipse.paho.client.mqttv3.internal.security.SSLSocketFactoryFactory.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 封装 Paho MqttAsyncClient，提供连接/发布/订阅/断开等操作，并触发 Spring 事件。
 */
@Slf4j
public class MqttClientWrapper {

    private final String name;
    private final MqttConfig.ClientConfig config;
    private final ApplicationEventPublisher publisher;
    private final ApplicationContext applicationContext;
    private MqttConnectOptions options;
    private volatile boolean connected;
    @Getter
    private MqttAsyncClient client;
    private MqttContext context;
    private final List<String> topicList = new CopyOnWriteArrayList<>();

    public MqttClientWrapper(String name, MqttConfig.ClientConfig config, ApplicationEventPublisher publisher,
                              ApplicationContext applicationContext) {
        this.name = name;
        this.config = config;
        this.publisher = publisher;
        this.applicationContext = applicationContext;
    }

    public boolean isConnected() {
        return connected && client != null && client.isConnected();
    }

    // ==================== 初始化 ====================

    public MqttClientWrapper init() {
        options = new MqttConnectOptions();
        options.setAutomaticReconnect(config.isAutomaticReconnection());
        options.setCleanSession(config.isCleanSession());
        options.setConnectionTimeout(config.getConnectionTimeout());
        options.setKeepAliveInterval(config.getKeepAliveInterval());
        options.setMaxReconnectDelay(config.getReconnectDelay());
        options.setMaxInflight(config.getMaxInflight());

        String version = config.getVersion();
        if ("3.1.1".equals(version)) {
            options.setMqttVersion(MQTT_VERSION_3_1_1);
        } else if ("3.1".equals(version)) {
            options.setMqttVersion(MQTT_VERSION_3_1);
        } else {
            options.setMqttVersion(MQTT_VERSION_DEFAULT);
        }

        if (StringUtils.isNotBlank(config.getUsername()) && StringUtils.isNotBlank(config.getPassword())) {
            options.setUserName(config.getUsername());
            options.setPassword(config.getPassword().toCharArray());
        }

        if (config.isSslEnabled()) {
            Properties sslProps = new Properties();
            MqttConfig.SslConfig ssl = config.getSsl();
            sslProps.setProperty(SSLPROTOCOL, ssl.getProtocol());
            sslProps.setProperty(TRUSTSTORE, ssl.getTruststore());
            sslProps.setProperty(TRUSTSTOREPWD, ssl.getTruststorePassword());
            sslProps.setProperty(TRUSTSTORETYPE, ssl.getTruststoreType());
            String keystore = ssl.getKeystore();
            if (StrUtil.isNotBlank(keystore)) {
                sslProps.setProperty(KEYSTORE, keystore);
                sslProps.setProperty(KEYSTOREPWD, ssl.getKeystorePassword());
                sslProps.setProperty(KEYSTORETYPE, ssl.getKeystoreType());
            }
            options.setSSLProperties(sslProps);
        }

        if (config.isWillEnabled()) {
            MqttConfig.WillConfig will = config.getWill();
            options.setWill(will.getTopic(), will.getPayload().getBytes(), will.getQos(), will.isRetained());
        }
        log.info("MQTT[{}] 初始化成功", name);
        return this;
    }

    // ==================== 连接 ====================

    private synchronized void doConnect(Map<String, Object> extras) {
        if (connected) {
            log.warn("MQTT[{}] 已连接，忽略重复连接", name);
            return;
        }
        try {
            String clientId = config.buildClientId();
            if (StringUtils.isNotBlank(config.getStorageDir())) {
                client = new MqttAsyncClient(config.getUrl(), clientId, new MqttDefaultFilePersistence(config.getStorageDir()));
            } else {
                client = new MqttAsyncClient(config.getUrl(), clientId, new MemoryPersistence());
            }
        } catch (Exception e) {
            log.error("MQTT[{}] 初始化失败", name, e);
            return;
        }
        context = MqttContext.builder()
                .clientName(name)
                .clientId(config.buildClientId())
                .putExtras(extras)
                .build();
        client.setManualAcks(config.isManualAcks());
        client.setCallback(new MqttCallbackAdapter(resolveCallback(), context, publisher));
        try {
            client.connect(options, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken token) {
                    connected = true;
                    log.info("MQTT[{}] 连接成功", name);
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_CONNECT_SUCCESS, context));
                }

                @Override
                public void onFailure(IMqttToken token, Throwable exception) {
                    log.error("MQTT[{}] 连接失败", name, exception);
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_CONNECT_FAIL, context));
                }
            });
        } catch (MqttException e) {
            log.error("MQTT[{}] 连接失败", name, e);
        }
    }

    public void connect() {
        doConnect(null);
    }

    public void connect(Map<String, Object> extras) {
        doConnect(extras);
    }

    private MqttCallbackExtended resolveCallback() {
        String className = config.getCallbackClass();
        if (StrUtil.isNotBlank(className)) {
            try {
                Class<?> clazz = Class.forName(className);
                if (applicationContext.getBeanNamesForType(clazz).length > 0) {
                    return (MqttCallbackExtended) applicationContext.getBean(clazz);
                }
                MqttCallbackExtended callback = (MqttCallbackExtended) clazz.getDeclaredConstructor().newInstance();
                applicationContext.getAutowireCapableBeanFactory().autowireBean(callback);
                return callback;
            } catch (Exception e) {
                log.error("MQTT[{}] 回调类实例化失败: {}", name, className, e);
            }
        }
        return new DefaultMqttCallback();
    }

    // ==================== 断开 & 销毁 ====================

    public void disconnect() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect(null, new IMqttActionListener() {
                    @Override
                    public void onSuccess(IMqttToken token) {
                        publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_DISCONNECT_SUCCESS, context));
                    }

                    @Override
                    public void onFailure(IMqttToken token, Throwable exception) {
                        publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_DISCONNECT_FAIL, context));
                    }
                });
                connected = false;
                log.info("MQTT[{}] 释放成功", name);
            } else {
                log.warn("MQTT[{}] 已断开或未连接", name);
            }
        } catch (MqttException e) {
            log.error("MQTT[{}] 释放失败", name, e);
        }
    }

    public void destroy() {
        disconnect();
        connected = false;
        options = null;
        client = null;
        context = null;
    }

    // ==================== 订阅 ====================

    public void subscribe(String topic, QosEnum qos) {
        try {
            client.subscribe(topic, qos.getValue(), null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken token) {
                    if (!topicList.contains(topic)) {
                        topicList.add(topic);
                    }
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_SUBSCRIBE_SUCCESS, context));
                }

                @Override
                public void onFailure(IMqttToken token, Throwable exception) {
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_SUBSCRIBE_FAIL, context));
                }
            });
        } catch (MqttException e) {
            log.error("MQTT[{}] 订阅失败: {}", name, topic, e);
        }
    }

    public void subscribe(String[] topics, QosEnum qos) {
        for (String topic : topics) {
            subscribe(topic, qos);
        }
    }

    public void subscribe(List<String> topics, QosEnum qos) {
        for (String topic : topics) {
            subscribe(topic, qos);
        }
    }

    // ==================== 取消订阅 ====================

    public void unsubscribeAll() {
        if (CollUtil.isEmpty(topicList)) {
            return;
        }
        for (String topic : topicList) {
            unsubscribe(topic);
        }
    }

    public void unsubscribe(String topic) {
        try {
            client.unsubscribe(topic, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken token) {
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_UN_SUBSCRIBE_SUCCESS, context));
                }

                @Override
                public void onFailure(IMqttToken token, Throwable exception) {
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_UN_SUBSCRIBE_FAIL, context));
                }
            });
        } catch (MqttException e) {
            log.error("MQTT[{}] 取消订阅失败: {}", name, topic, e);
        }
    }

    public void unsubscribe(String[] topics) {
        for (String topic : topics) {
            unsubscribe(topic);
        }
    }

    public void unsubscribe(List<String> topics) {
        for (String topic : topics) {
            unsubscribe(topic);
        }
    }

    // ==================== 发布 ====================

    public void publish(String topic, byte[] payload, QosEnum qos, boolean retained) {
        try {
            client.publish(topic, payload, qos.getValue(), retained, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken token) {
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_PUBLISH_SUCCESS, context));
                }

                @Override
                public void onFailure(IMqttToken token, Throwable exception) {
                    publisher.publishEvent(new MqttEvent(MqttClientWrapper.this, MqttEvent.Type.MQTT_PUBLISH_FAIL, context));
                }
            });
        } catch (MqttException e) {
            log.error("MQTT[{}] 发布失败: {}", name, topic, e);
        }
    }

    public void publish(String topic, String payload, QosEnum qos, boolean retained) {
        publish(topic, payload.getBytes(), qos, retained);
    }

    public void publish(String topic, String payload, QosEnum qos) {
        publish(topic, payload.getBytes(), qos, false);
    }

    // ==================== 手动确认 ====================

    public void ack(MqttMessage message) {
        try {
            if (config.isManualAcks() && message.getQos() >= QosEnum.QOS_AT_LEAST_ONCE.getValue()) {
                client.messageArrivedComplete(message.getId(), message.getQos());
            }
        } catch (MqttException e) {
            log.error("MQTT[{}] 消息确认失败", name, e);
        }
    }
}
