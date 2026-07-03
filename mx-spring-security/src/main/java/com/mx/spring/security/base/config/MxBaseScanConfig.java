package com.mx.spring.security.base.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 框架基础扫描：@ComponentScan("com.mx") + @MapperScan(framework mappers)
 *
 * 通过 @Import 方式加载，和用户自定义的 @ComponentScan / @MapperScan 互不干扰。
 */
@Configuration
@ComponentScan(basePackages = "com.mx")
@MapperScan(basePackages = "com.mx.spring.security.web.mapper")
public class MxBaseScanConfig {
}
