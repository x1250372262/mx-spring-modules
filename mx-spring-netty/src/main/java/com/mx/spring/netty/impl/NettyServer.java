package com.mx.spring.netty.impl;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.netty.config.RuntimeServerConfig;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: netty服务端
 */
@Slf4j
public class NettyServer {

    private final RuntimeServerConfig config;

    private final EventLoopGroup bossGroup = new NioEventLoopGroup();
    private final EventLoopGroup workerGroup = new NioEventLoopGroup();

    private volatile ServerBootstrap serverBootstrap;
    private volatile Channel serverChannel;


    public NettyServer(RuntimeServerConfig config) {
        this.config = config;
    }

    // ================= INIT =================

    public synchronized void init() {
        if (serverBootstrap != null) {
            return;
        }
        String name = config.getName();
        serverBootstrap = new ServerBootstrap();

        serverBootstrap.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class);
        config.getOptionConfig().serverOptionConfig(name, serverBootstrap);

        serverBootstrap.handler(new LoggingHandler(LogLevel.INFO))
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ChannelPipeline channelPipeline = ch.pipeline();
                        channelPipeline.addLast(new LoggingHandler(LogLevel.INFO));
                        if (config.getReaderIdleTime() != null && config.getWriterIdleTime() != null && config.getAllIdleTime() != null && config.getHeartHandler() != null) {
                            channelPipeline.addLast(new IdleStateHandler(config.getReaderIdleTime(), config.getWriterIdleTime(), config.getAllIdleTime()));
                        }
                        config.getHandlerConfig().serverHandlerConfig(name, channelPipeline);
                        if (config.getHeartHandler() != null) {
                            channelPipeline.addLast(config.getHeartHandler());
                        }
                    }
                });

        log.info("Netty server init success: {}", name);
    }

    // ================= START =================

    public void start() throws Exception {
        if (serverBootstrap == null) {
            throw new MxException("Netty server not init");
        }
        int port = config.getPort();

        ChannelFuture future = serverBootstrap.bind(port).sync();
        serverChannel = future.channel();

        log.info(StrUtil.format("Server [{}] started on port [{}]",
                config.getName(), port));
    }

    // ================= STOP =================

    public void stop() {

        try {
            if (serverChannel != null) {
                serverChannel.close();
            }

            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();

            serverBootstrap = null;

            log.info("Netty Server stopped: {}", config.getName());
        } catch (Exception e) {
            log.error("stop error: {}", config.getName(), e);
        }
    }
}