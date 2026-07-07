package com.ceshi.app.netty;

import cn.hutool.extra.spring.SpringUtil;
import com.ceshi.app.netty.client.ClientMx1Decoder;
import com.ceshi.app.netty.client.ClientMx1Handler;
import com.ceshi.app.netty.client.ClientMxDecoder;
import com.ceshi.app.netty.client.ClientMxHandler;
import com.ceshi.app.netty.server.Mx1Decoder;
import com.ceshi.app.netty.server.Mx1Handler;
import com.ceshi.app.netty.server.MxDecoder;
import com.ceshi.app.netty.server.MxHandler;
import com.ceshi.app.netty.websocket.WebsocketHandler;
import com.mx.spring.netty.config.IHandlerConfig;
import com.mx.spring.netty.websocket.IMxWebsocketHandler;
import io.netty.channel.ChannelPipeline;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/6.
 * @Time: 17:00.
 * @Description:
 */
@Primary
@Component
public class MxDefaultHandlerConfigImpl implements IHandlerConfig {
    @Override
    public void serverHandlerConfig(String name, ChannelPipeline channelPipeline) {
        if ("default".equals(name)) {
            channelPipeline.addLast(SpringUtil.getBean(MxDecoder.class));
            channelPipeline.addLast(SpringUtil.getBean(MxHandler.class));
        } else {
            channelPipeline.addLast(SpringUtil.getBean(Mx1Decoder.class));
            channelPipeline.addLast(SpringUtil.getBean(Mx1Handler.class));
        }
    }

    @Override
    public void clientHandlerConfig(String name, ChannelPipeline channelPipeline) {
        if ("default".equals(name)) {
            channelPipeline.addLast(SpringUtil.getBean(ClientMxDecoder.class));
            channelPipeline.addLast(SpringUtil.getBean(ClientMxHandler.class));
        } else {
            channelPipeline.addLast(SpringUtil.getBean(ClientMx1Decoder.class));
            channelPipeline.addLast(SpringUtil.getBean(ClientMx1Handler.class));
        }
    }

    @Override
    public List<IMxWebsocketHandler> websocketHandlerConfig(String name) {
        return List.of(SpringUtil.getBean(WebsocketHandler.class));
    }
}
