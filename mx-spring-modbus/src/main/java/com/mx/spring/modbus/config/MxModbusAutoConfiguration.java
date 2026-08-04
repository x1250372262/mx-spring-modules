package com.mx.spring.modbus.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * mx-spring-modbus 自动配置
 *
 * @author mengxiang
 */
@AutoConfiguration
@EnableConfigurationProperties(ModbusConfig.class)
public class MxModbusAutoConfiguration {
}
