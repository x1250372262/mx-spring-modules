package com.mx.spring.dev.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * mx-spring-dev 自动配置：注册系统配置
 *
 * @author mengxiang
 */
@AutoConfiguration
@EnableConfigurationProperties(MxConfig.class)
public class MxDevAutoConfiguration {

}
