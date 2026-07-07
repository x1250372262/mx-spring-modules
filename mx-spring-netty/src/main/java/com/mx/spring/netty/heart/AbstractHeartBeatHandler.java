package com.mx.spring.netty.heart;

import cn.hutool.core.util.StrUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 抽象心跳
 */
@ChannelHandler.Sharable
@Slf4j
public abstract class AbstractHeartBeatHandler extends ChannelInboundHandlerAdapter {

    private static final String MESSAGE = "netty异常，ip:{},端口:{}";

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        InetSocketAddress ipSocket = (InetSocketAddress) ctx.channel().remoteAddress();
        log.info(StrUtil.format("ip:{},端口:{}通道激活成功", ipSocket.getHostString(), ipSocket.getPort()));
        ctx.fireChannelActive();
    }


    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        // 检查 ctx 和 evt 是否为空
        if (ctx == null || evt == null) {
            log.warn("Context or event is null, skipping event handling.");
            return;
        }
        if (evt instanceof IdleStateEvent event) {
            if (event.state() == IdleState.READER_IDLE) {
                onReaderIdle(ctx);
            } else if (event.state() == IdleState.WRITER_IDLE) {
                onWriterIdle(ctx);
            } else if (event.state() == IdleState.ALL_IDLE) {
                onAllIdle(ctx);
            }
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }


    private void onHandle(ChannelHandlerContext ctx) {
        InetSocketAddress ipSocket = (InetSocketAddress) ctx.channel().remoteAddress();
        log.debug(StrUtil.format("ip:{},端口:{}客户端长时间未发送消息", ipSocket.getHostString(), ipSocket.getPort()));
        ctx.channel().close();
    }

    /**
     * 读空闲触发的逻辑（默认空实现）
     */
    public void onReaderIdle(ChannelHandlerContext ctx) {
        onHandle(ctx);
    }

    /**
     * 写空闲触发的逻辑（默认空实现）
     */
    public void onWriterIdle(ChannelHandlerContext ctx) {
        onHandle(ctx);
    }

    /**
     * 读写空闲触发的逻辑（默认空实现）
     */
    public void onAllIdle(ChannelHandlerContext ctx) {
        onHandle(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        String ip = "未知";
        String port = "未知";
        if (ctx != null) {
            InetSocketAddress ipSocket = (InetSocketAddress) ctx.channel().remoteAddress();
            ip = ipSocket.getHostString();
            port = String.valueOf(ipSocket.getPort());
        }
        log.error(StrUtil.format(MESSAGE, ip, port), cause);
        throw new RuntimeException(StrUtil.format(MESSAGE, ip, port), cause);
    }
}
