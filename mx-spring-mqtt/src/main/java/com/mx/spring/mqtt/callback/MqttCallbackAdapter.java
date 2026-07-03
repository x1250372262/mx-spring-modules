package com.mx.spring.mqtt.callback;

import com.mx.spring.mqtt.MqttContext;
import com.mx.spring.mqtt.MqttEvent;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.ApplicationEventPublisher;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 回调委托包装器：在 Paho 事件上触发 Spring 事件，并委托给用户自定义回调。
 */
@Slf4j
public class MqttCallbackAdapter implements MqttCallbackExtended {

    private final MqttCallbackExtended delegate;
    private final MqttContext mqttContext;
    private final ApplicationEventPublisher publisher;

    public MqttCallbackAdapter(MqttCallbackExtended delegate, MqttContext mqttContext, ApplicationEventPublisher publisher) {
        this.delegate = delegate != null ? delegate : new DefaultMqttCallback();
        this.mqttContext = mqttContext;
        this.publisher = publisher;
    }

    @Override
    public void connectComplete(boolean reconnect, String serverUri) {
        log.info("MQTT[{}] 连接恢复: {} 重连: {}", mqttContext.getClientName(), serverUri, reconnect);
        delegate.connectComplete(reconnect, serverUri);
        if (reconnect) {
            publisher.publishEvent(new MqttEvent(this, MqttEvent.Type.MQTT_RECONNECT_SUCCESS, mqttContext));
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.warn("MQTT[{}] 连接丢失", mqttContext.getClientName(), cause);
        delegate.connectionLost(cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        delegate.messageArrived(topic, message);
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        delegate.deliveryComplete(token);
    }
}
