package com.mx.spring.security.base.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * 安全模块自身的 Mapper 扫描。
 * <p>
 * 原先挂在 mx-spring-dev 的 {@code MxBaseScanConfig} 上，导致 dev 反向依赖 security 的包名，故下沉到本模块。
 */
@Configuration
@MapperScan(basePackages = "com.mx.spring.security.web.mapper")
public class SecurityMapperScanConfig {
}
