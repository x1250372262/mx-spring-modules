package com.mx.spring.netty;

import com.mx.spring.netty.config.RuntimeBaseConfig;
import com.mx.spring.netty.config.RuntimeServerConfig;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description:  NETTY 事件，通过 Spring {@link org.springframework.context.event.EventListener} 监听。
 */
@Getter
public class NettyEvent extends ApplicationEvent {

    public enum Type {


        /**
         * netty 服务端全部初始化成功
         */
        SERVER_INIT_ALL_SUCCESS,
        /**
         * netty 服务端初始化成功
         */
        SERVER_INIT_SUCCESS,

        /**
         * netty 服务端初始化失败
         */
        SERVER_INIT_FAILED,

        /**
         * websocket 初始化成功
         */
        WEBSOCKET_INIT_SUCCESS,

        /**
         * websocket 初始化失败
         */
        WEBSOCKET_INIT_FAILED;

    }

    private final Type type;

    private final RuntimeBaseConfig config;

    public NettyEvent(Object source, Type type, RuntimeBaseConfig config) {
        super(source);
        this.type = type;
        this.config = config;
    }

    public NettyEvent(Object source, Type type) {
        super(source);
        this.type = type;
        this.config = null;
    }
}
