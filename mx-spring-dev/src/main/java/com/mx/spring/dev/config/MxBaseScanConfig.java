package com.mx.spring.dev.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 框架基础扫描：@ComponentScan("com.mx")
 * <p>
 * 通过 @Import 方式加载，和用户自定义的 @ComponentScan / @MapperScan 互不干扰。
 */
@Configuration
@ComponentScan(basePackages = "com.mx")
public class MxBaseScanConfig {
}
