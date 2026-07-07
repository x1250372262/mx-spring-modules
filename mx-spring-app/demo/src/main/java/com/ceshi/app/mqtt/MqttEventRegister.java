//package com.ceshi.app.mqtt;
//
//import com.mx.spring.mqtt.Mqtt;
//import com.mx.spring.mqtt.MqttEvent;
//import com.mx.spring.mqtt.MqttManager;
//import com.mx.spring.mqtt.enums.QosEnum;
//import com.mx.spring.security.base.model.SecurityOperationLog;
//import com.mx.spring.security.event.OperationLogEvent;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.event.EventListener;
//import org.springframework.core.annotation.Order;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Component;
//
/// **
// * @Author: xujianpeng.
// * @Date 2026/7/6.
// * @Time: 16:21.
// * @Description:
// */
//@Component
//@Slf4j
//@RequiredArgsConstructor
//public class MqttEventRegister {
//
//    private final Mqtt mqtt;
//
//    @Async
//    @Order
//    @EventListener(MqttEvent.class)
//    public void saveSysLog(MqttEvent event) {
//        switch (event.getType()) {
//            case MQTT_CONNECT_SUCCESS:
//            case MQTT_RECONNECT_SUCCESS: {
//                log.info("mqtt连接成功");
//                mqtt.subscribe("default","mx/pub", QosEnum.QOS_EXACTLY_ONCE);
//                mqtt.subscribe("other","mx/pub", QosEnum.QOS_EXACTLY_ONCE);
//            }
//        }
//    }
//}
