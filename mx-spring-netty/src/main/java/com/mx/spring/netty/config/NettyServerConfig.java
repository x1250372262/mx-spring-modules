package com.mx.spring.netty.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 服务端配置类，对应配置前缀 mx.netty.server
 */
@Data
@Component
@ConfigurationProperties(prefix = "mx.netty.server")
public class NettyServerConfig {

    /**
     * 是否启用 Netty 服务端
     */
    private boolean enabled = false;

    /**
     * 服务端名称（可以指定多个，默认 default）
     */
    private String name = "default";

    /**
     * 对应 default, ceshi 等动态key
     */
    private Map<String, ServerConfig> servers;

    @Data
    public static class ServerConfig {

        /**
         * 服务地址（默认 127.0.0.1）
         */
        private String host = "127.0.0.1";

        /**
         * 服务端端口（优先级最高）
         */
        private Integer port;

        /**
         * 心跳维护时间（格式：读空闲|写空闲|读写空闲，单位秒，默认空不维护）
         */
        private String heartBeatTime;

        /**
         * 心跳实现类 当heartBeatTime不等于0的时候有效 继承com.mx.spring.netty.heart.AbstractHeartBeatHandler类
         */
        private String heartBeatClass;

    }

}
