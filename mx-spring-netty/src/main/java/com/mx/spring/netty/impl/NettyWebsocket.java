package com.mx.spring.netty.impl;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.netty.config.RuntimeWebsocketConfig;
import com.mx.spring.netty.websocket.MappingHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: netty websocket
 */
@Slf4j
public class NettyWebsocket {

    private final RuntimeWebsocketConfig config;
    private final EventLoopGroup boosGroup = new NioEventLoopGroup();
    private final EventLoopGroup workGroup = new NioEventLoopGroup();
    private volatile ServerBootstrap websocketBootstrap;
    private boolean started = false;

    public NettyWebsocket(RuntimeWebsocketConfig config) {
        this.config = config;
    }

    public synchronized void init() {
        if (websocketBootstrap != null) {
            return;
        }
        String name = config.getName();
        websocketBootstrap = new ServerBootstrap();
        websocketBootstrap.group(boosGroup, workGroup).channel(NioServerSocketChannel.class);
        config.getOptionConfig().wsOptionConfig(name, websocketBootstrap);

        websocketBootstrap.handler(new LoggingHandler(LogLevel.INFO)).childHandler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel ch) {
                ChannelPipeline channelPipeline = ch.pipeline();
                channelPipeline.addLast(new LoggingHandler(LogLevel.INFO));
                if (config.getReaderIdleTime() != null && config.getWriterIdleTime() != null && config.getAllIdleTime() != null && config.getHeartHandler() != null) {
                    channelPipeline.addLast(new IdleStateHandler(config.getReaderIdleTime(), config.getWriterIdleTime(), config.getAllIdleTime()));
                }
                channelPipeline.addLast(new HttpServerCodec());
                channelPipeline.addLast(new HttpObjectAggregator(65536));
                channelPipeline.addLast(new MappingHandler(config));
                channelPipeline.addLast(new WebSocketServerProtocolHandler(config.getMapping(), true));
                if (config.getHeartHandler() != null) {
                    channelPipeline.addLast(config.getHeartHandler());
                }
            }
        });
        log.info("初始化websocket server成功");
    }

    public void start() throws Exception {
        if (started) {
            log.warn("websocket Server 已启动，忽略重复启动");
            return;
        }
        if (websocketBootstrap == null) {
            init();
        }
        Integer port = config.getPort();
        websocketBootstrap.bind(port).sync();
        log.info(StrUtil.format("服务端口{}websocket启动成功", port));
        started = true;
    }

    public void stop() {
        //优雅退出，释放线程池
        boosGroup.shutdownGracefully();
        workGroup.shutdownGracefully();
        websocketBootstrap = null;
        started = false;
        log.info("Netty Websocket 已停止");
    }

}
