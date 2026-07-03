package com.mx.spring.mqtt;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description:  MQTT 事件，通过 Spring {@link org.springframework.context.event.EventListener} 监听。
 * <pre>{@code
 * @EventListener
 * public void onMqttEvent(MqttEvent event) {
 *     switch (event.getType()) {
 *         case CONNECT_SUCCESS -> log.info("连接成功: {}", event.getMqttContext().getClientName());
 *         case PUBLISH_SUCCESS -> log.info("发布成功");
 *     }
 * }
 * }</pre>
 */
@Getter
public class MqttEvent extends ApplicationEvent {

    public enum Type {

        /**
         * MQTT 连接成功
         */
        MQTT_CONNECT_SUCCESS,

        /**
         * MQTT 重连成功
         */
        MQTT_RECONNECT_SUCCESS,

        /**
         * MQTT 断开连接成功
         */
        MQTT_CONNECT_FAIL,

        /**
         * MQTT 断开连接失败
         */
        MQTT_DISCONNECT_SUCCESS,

        /**
         * MQTT 断开连接失败
         */
        MQTT_DISCONNECT_FAIL,

        /**
         * MQTT 订阅成功
         */
        MQTT_SUBSCRIBE_SUCCESS,

        /**
         * MQTT 订阅失败
         */
        MQTT_SUBSCRIBE_FAIL,

        /**
         * MQTT 取消订阅成功
         */
        MQTT_UN_SUBSCRIBE_SUCCESS,

        /**
         * MQTT 取消订阅失败
         */
        MQTT_UN_SUBSCRIBE_FAIL,

        /**
         * MQTT 发布成功
         */
        MQTT_PUBLISH_SUCCESS,

        /**
         * MQTT 发布失败
         */
        MQTT_PUBLISH_FAIL,
    }

    private final Type type;
    private final MqttContext mqttContext;

    public MqttEvent(Object source, Type type, MqttContext mqttContext) {
        super(source);
        this.type = type;
        this.mqttContext = mqttContext;
    }
}
