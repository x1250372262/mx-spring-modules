package com.mx.spring.mqtt.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * mx-spring-mqtt 自动配置
 *
 * @author mengxiang
 */
@AutoConfiguration
@EnableConfigurationProperties(MqttConfig.class)
public class MxMqttAutoConfiguration {
}
