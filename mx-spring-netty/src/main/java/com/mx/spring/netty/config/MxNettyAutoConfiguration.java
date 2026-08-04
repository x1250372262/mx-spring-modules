package com.mx.spring.netty.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * mx-spring-netty 自动配置
 *
 * @author mengxiang
 */
@AutoConfiguration
@EnableConfigurationProperties({NettyServerConfig.class, NettyClientConfig.class, NettyWebsocketConfig.class})
public class MxNettyAutoConfiguration {
}
