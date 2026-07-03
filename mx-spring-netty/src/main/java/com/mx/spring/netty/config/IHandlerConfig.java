package com.mx.spring.netty.config;

import com.mx.spring.netty.websocket.IMxWebsocketHandler;
import io.netty.channel.ChannelPipeline;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description:
 */
public interface IHandlerConfig {

    /**
     * 配置服务端option
     *
     * @param name
     * @param channelPipeline
     */
    void serverHandlerConfig(String name, ChannelPipeline channelPipeline);

    /**
     * 配置客户端option
     *
     * @param name
     * @param channelPipeline
     */
    void clientHandlerConfig(String name, ChannelPipeline channelPipeline);


    /**
     * 配置ws option
     *
     * @param name
     */
    List<Class<? extends IMxWebsocketHandler>> websocketHandlerConfig(String name);

}
