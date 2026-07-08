package com.mx.spring.netty.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: WebSocket 配置类，对应配置前缀 mx.netty.websocket
 */
@Data
@Component
@ConfigurationProperties(prefix = "mx.netty.websocket")
public class NettyWebsocketConfig {

    /**
     * 是否启用 WebSocket 默认 false
     */
    private boolean enabled = false;

    /**
     * WebSocket 服务端名称，默认 websocket_server
     */
    private String name = "websocket";

    /**
     * WebSocket 端口（默认 8756）
     */
    private Integer port = 8756;

    /**
     * websocket请求路径前缀 默认/websocket
     */
    private String mapping = "/websocket";

    /**
     * websocket 处理器所在包 多个用|分割 实现 com.mx.spring.netty.websocket.IMxWebsocketHandler
     */
    private String handlerPackage;

    /**
     * 心跳维护时间（格式：读空闲|写空闲|读写空闲，单位秒，默认空不维护）
     */
    private String heartBeatTime;

    /**
     * 心跳实现类 当heartBeatTime不等于0的时候有效 继承com.mx.spring.netty.heart.AbstractHeartBeatHandler类
     */
    private String heartBeatClass;
}
