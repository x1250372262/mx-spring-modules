package com.mx.spring.mqtt;

import com.mx.spring.mqtt.config.MqttConfig;
import com.mx.spring.mqtt.enums.QosEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: MQTT 操作模板，实现 SmartLifecycle 在启动时初始化客户端
 * <pre>{@code
 * @Autowired
 * private MqttTemplate mqttTemplate;
 *
 * mqttTemplate.publish("default", "/test/topic", "hello", QosEnum.QOS_AT_LEAST_ONCE);
 * mqttTemplate.subscribe("default", "/test/#", QosEnum.QOS_AT_LEAST_ONCE);
 * }</pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Mqtt implements SmartLifecycle {

    private final MqttConfig mqttConfig;
    private final MqttManager mqttManager;

    private volatile boolean running;

    // ==================== SmartLifecycle ====================

    @Override
    public void start() {
        if (!mqttConfig.isEnabled()) {
            log.info("MQTT 模块已禁用");
            return;
        }
        String[] names = StringUtils.split(mqttConfig.getName(), "|");
        if (names == null || names.length == 0) {
            log.warn("未配置 MQTT 客户端名称");
            return;
        }
        for (String name : names) {
            name = name.trim();
            MqttConfig.ClientConfig config = mqttConfig.getConfigMap().get(name);
            if (config == null) {
                log.warn("MQTT[{}] 配置未找到，跳过初始化", name);
                continue;
            }
            mqttManager.getOrCreate(name, config);
            log.info("MQTT[{}] 初始化成功", name);
        }
        if (mqttConfig.isAutoInit()) {
            mqttManager.connectAll();
            log.info("MQTT 自动连接完成，客户端数: {}", names.length);
        }
        running = true;
    }

    @Override
    public void stop() {
        mqttManager.destroyAll();
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public int getPhase() {
        return 0;
    }

    // ==================== 连接管理 ====================

    public void connect(String name) {
        mqttManager.get(name).connect();
    }

    public void connect(String name, Map<String, Object> extras) {
        mqttManager.get(name).connect(extras);
    }

    public void connectAll() {
        mqttManager.connectAll();
    }

    public void disconnect(String name) {
        mqttManager.get(name).disconnect();
    }

    public void disconnectAll() {
        mqttManager.disconnectAll();
    }

    public boolean isConnected(String name) {
        MqttClientWrapper wrapper = mqttManager.get(name);
        return wrapper != null && wrapper.isConnected();
    }

    // ==================== 发布 ====================

    public void publish(String name, String topic, byte[] payload, QosEnum qos, boolean retained) {
        mqttManager.get(name).publish(topic, payload, qos, retained);
    }

    public void publish(String name, String topic, String payload, QosEnum qos, boolean retained) {
        mqttManager.get(name).publish(topic, payload, qos, retained);
    }

    public void publish(String name, String topic, String payload, QosEnum qos) {
        mqttManager.get(name).publish(topic, payload, qos);
    }

    // ==================== 订阅 ====================

    public void subscribe(String name, String topic, QosEnum qos) {
        mqttManager.get(name).subscribe(topic, qos);
    }

    public void subscribe(String name, String[] topics, QosEnum qos) {
        mqttManager.get(name).subscribe(topics, qos);
    }

    // ==================== 取消订阅 ====================

    public void unsubscribe(String name, String topic) {
        mqttManager.get(name).unsubscribe(topic);
    }

    public void unsubscribeAll(String name) {
        mqttManager.get(name).unsubscribeAll();
    }

    // ==================== 动态管理 ====================

    public boolean addClient(String name, MqttConfig.ClientConfig config) {
        return mqttManager.add(name, config);
    }

    public boolean addAndConnect(String name, MqttConfig.ClientConfig config, Map<String, Object> extras) {
        return mqttManager.addAndConnect(name, config, extras);
    }

    public boolean removeClient(String name) {
        return mqttManager.remove(name);
    }

    // ==================== 底层客户端 ====================

    public MqttAsyncClient getAsyncClient(String name) {
        return mqttManager.getAsyncClient(name);
    }
}
