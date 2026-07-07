//package com.ceshi.app.controller;
//
//import cn.hutool.core.thread.ThreadUtil;
//import com.mx.spring.dev.annotation.MxRestController;
//import com.mx.spring.dev.result.MxResult;
//import com.mx.spring.dev.support.json.JSONObject;
//import com.mx.spring.mqtt.Mqtt;
//import com.mx.spring.mqtt.MqttManager;
//import com.mx.spring.mqtt.config.MqttConfig;
//import com.mx.spring.mqtt.enums.QosEnum;
//import com.mx.spring.security.base.annotation.NoLogin;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//
///**
// * @Author: mengxiang.
// * @Date 2026/06/26.
// * @Time: 12:00.
// * @Description: 全局异常处理
// */
//@MxRestController
//@RequestMapping("/mqtt")
//@NoLogin
//@RequiredArgsConstructor
//public class MqttController {
//
//    private final Mqtt mqtt;
//
//    private final MqttManager mqttManager;
//
//    @GetMapping("/pub")
//    public MxResult test(String name) {
//        JSONObject jsonObject1 = new JSONObject();
//        jsonObject1.put("name1",name);
//        JSONObject jsonObject2 = new JSONObject();
//        jsonObject2.put("name2",name);
//        mqtt.publish("default","mx/sub",jsonObject1.toJsonString(), QosEnum.QOS_EXACTLY_ONCE);
//        mqtt.publish("other","mx/sub",jsonObject2.toJsonString(), QosEnum.QOS_EXACTLY_ONCE);
//        return MxResult.ok();
//    }
//
//    @GetMapping("/create")
//    public MxResult create() {
//        MqttConfig.ClientConfig clientConfig = MqttConfig.ClientConfig.builder()
//                .url("tcp://127.0.0.1:1883")
//                .clientId("mx-spring-boot-ceshi")
//                .username("mx")
//                .password("123456")
//                .callbackClass("com.ceshi.app.mqtt.MxMqttCallBack")
//                .build();
//        mqtt.addAndConnect("ceshi", clientConfig,null);
////        ThreadUtil.safeSleep(3000);
////        mqtt.subscribe("ceshi","mx/pub", QosEnum.QOS_EXACTLY_ONCE);
//        return MxResult.ok();
//    }
//
//
//
//}
