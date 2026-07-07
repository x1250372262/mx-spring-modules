package com.ceshi.app.netty.client;

import com.mx.spring.netty.heart.DefaultClientHeartImpl;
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
public class MxDefaultClientHeartImpl extends DefaultClientHeartImpl {
    @Override
    public void onReaderIdle(ChannelHandlerContext ctx) {
        log.info("ip:{},端口:{}服务端长时间没有消息", ctx.channel().remoteAddress(), ctx.channel().localAddress());
        ctx.channel().close();
    }
}
