package com.mx.spring.netty.websocket;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
@Slf4j
@ChannelHandler.Sharable
public abstract class AbstractWebsocketHandler implements IMxWebsocketHandler {

    @Override
    public void onOpen(ChannelHandlerContext ctx) throws Exception {
        log.info("onOpen");
    }

    /**
     * 消息到达
     *
     * @param ctx 会话
     * @param msg 消息
     * @throws Exception
     */
    @Override
    public abstract void onMessage(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception;

    @Override
    public void onClose(ChannelHandlerContext ctx) throws Exception {
        log.info("onClose");
    }

    @Override
    public void onError(ChannelHandlerContext ctx, Throwable t) throws Exception {
        log.info("onError");
    }
}
