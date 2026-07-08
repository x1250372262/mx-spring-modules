package com.mx.spring.mqtt;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.mqtt.config.MqttConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: MQTT 客户端管理器，负责客户端的生命周期管理。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MqttManager {

    public static final String DEFAULT_NAME = "default";

    private final Map<String, MqttClientWrapper> clientMap = new ConcurrentHashMap<>();
    private final ApplicationEventPublisher publisher;
    private final ApplicationContext applicationContext;

    // ==================== 查找 / 创建 ====================

    public MqttClientWrapper get(String name) {
        MqttClientWrapper client = clientMap.get(name);
        if (client == null) {
            throw new IllegalStateException(StrUtil.format("MQTT[{}] 未初始化，请先初始化", name));
        }
        return client;
    }

    public MqttClientWrapper get() {
        return get(DEFAULT_NAME);
    }

    public MqttClientWrapper getOrCreate(String name, MqttConfig.ClientConfig config) {
        return clientMap.computeIfAbsent(name,
                k -> new MqttClientWrapper(name, config, publisher, applicationContext).init());
    }

    public MqttAsyncClient getAsyncClient(String name) {
        return get(name).getClient();
    }

    // ==================== 批量操作 ====================

    public void connectAll() {
        clientMap.values().forEach(w -> w.connect(null));
    }

    public void connectAll(Map<String, Object> extras) {
        clientMap.values().forEach(w -> w.connect(extras));
    }

    public void disconnectAll() {
        clientMap.values().forEach(MqttClientWrapper::disconnect);
    }

    public void destroyAll() {
        clientMap.values().forEach(MqttClientWrapper::destroy);
        clientMap.clear();
    }

    // ==================== 动态管理 ====================

    public boolean add(String name, MqttConfig.ClientConfig config) {
        if (clientMap.containsKey(name)) {
            log.error("MQTT[{}] 已存在", name);
            return false;
        }
        clientMap.put(name, new MqttClientWrapper(name, config, publisher, applicationContext).init());
        return true;
    }

    public boolean addAndConnect(String name, MqttConfig.ClientConfig config, Map<String, Object> extras) {
        if (!add(name, config)) {
            return false;
        }
        get(name).connect(extras);
        return true;
    }

    public boolean remove(String name) {
        MqttClientWrapper client = clientMap.remove(name);
        if (client == null) {
            return true;
        }
        client.unsubscribeAll();
        client.disconnect();
        client.destroy();
        return true;
    }
}
