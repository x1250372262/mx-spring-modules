//package com.ceshi.app.mqtt;
//
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.ceshi.app.mapper.IProductMapper;
//import com.mx.spring.dev.support.json.JSON;
//import com.mx.spring.dev.support.json.JSONObject;
//import com.mx.spring.mqtt.callback.DefaultMqttCallback;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.eclipse.paho.client.mqttv3.MqttMessage;
//import org.springframework.stereotype.Component;
//
/// **
// * @Author: xujianpeng.
// * @Date 2026/7/6.
// * @Time: 16:20.
// * @Description:
// */
//@Component
//@Slf4j
//@RequiredArgsConstructor
//public class MxMqttCallBack extends DefaultMqttCallback {
//
//    private final IProductMapper iProductMapper;
//
//    @Override
//    public void messageArrived(String topic, MqttMessage message) {
//        log.info("topic:{},message:{}", topic, message);
/// /        try {
/// /            log.info(JSON.toJSONString(iProductMapper.findAll(null, null)));
/// /        } catch (Exception e) {
/// /            log.error(e.getMessage(), e);
/// /        }
//
//    }
//}
