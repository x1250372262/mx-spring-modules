package com.mx.spring.netty.config.impl;

import com.mx.spring.netty.config.IHandlerConfig;
import com.mx.spring.netty.websocket.IMxWebsocketHandler;
import io.netty.channel.ChannelPipeline;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description:
 */
@Component
@ConditionalOnMissingBean(IHandlerConfig.class)
public class DefaultHandlerConfigImpl implements IHandlerConfig {

    @Override
    public void serverHandlerConfig(String name, ChannelPipeline channelPipeline) {
    }

    @Override
    public void clientHandlerConfig(String name, ChannelPipeline channelPipeline) {

    }

    @Override
    public List<Class<? extends IMxWebsocketHandler>> websocketHandlerConfig(String name) {
        return List.of();
    }

}
