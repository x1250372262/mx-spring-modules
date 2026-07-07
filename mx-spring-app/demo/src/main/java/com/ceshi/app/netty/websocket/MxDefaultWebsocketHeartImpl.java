package com.ceshi.app.netty.websocket;

import com.mx.spring.netty.heart.DefaultServerHeartImpl;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
@Slf4j
@ChannelHandler.Sharable
public class MxDefaultWebsocketHeartImpl extends DefaultServerHeartImpl {
    @Override
    public void onReaderIdle(ChannelHandlerContext ctx) {
        log.info("ip:{},端口:{}客户端长时间未发送消息123123123", ctx.channel().remoteAddress(), ctx.channel().localAddress());
        ctx.channel().close();
    }

    @Override
    public void channelUnregistered(ChannelHandlerContext ctx) throws Exception {
        log.info("ip:{},端口:{}连接断开", ctx.channel().remoteAddress(), ctx.channel().localAddress());
        ctx.fireChannelUnregistered();
        ctx.channel().close();
    }

}
