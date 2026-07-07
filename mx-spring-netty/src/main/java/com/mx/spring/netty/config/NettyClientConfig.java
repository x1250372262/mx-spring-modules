package com.mx.spring.netty.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 客户端配置类，对应配置前缀 mx.netty.client
 */
@Data
@Component
@ConfigurationProperties(prefix = "mx.netty.client")
public class NettyClientConfig {

    /**
     * 是否开启 Netty 客户端
     */
    private Boolean enable = false;

    /**
     * 客户端名称（可以指定多个，默认 default）
     */
    private String name = "default";

    private Map<String, ClientConfig> clients; // 对应 default, ceshi 等动态key

    @Data
    public static class ClientConfig {
        /**
         * 远程连接地址（格式：ip:port，多个用 | 分割）
         */
        private String remoteAddress;

        /**
         * 心跳维护时间（格式：读空闲|写空闲|读写空闲，单位秒，默认空不维护）
         */
        private String heartBeatTime;

        /**
         * 心跳实现类 当heartBeatTime不等于0的时候有效 继承com.mx.spring.netty.heart.AbstractHeartBeatHandler类
         * 需要断线重连功能 需要继承com.mx.spring.netty.heart.DefaultClientHeartImpl类
         */
        private String heartBeatClass;

        /**
         * 断线重连配置
         */
        private ReconnectConfig reconnect = new ReconnectConfig();
    }


    /**
     * 断线重连内部配置类
     */
    @Data
    public static class ReconnectConfig {
        /**
         * 是否开启断线重连
         */
        private boolean enabled = false;
        /**
         * 最大重连次数（<=0 代表无限次）
         */
        private int maxAttempts = 3;
        /**
         * 重连间隔（秒）
         */
        private int interval = 10;
    }
}
