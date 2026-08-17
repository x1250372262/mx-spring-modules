package com.mx.spring.netty.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.netty.bean.ClientContext;
import com.mx.spring.netty.bean.RemoteAddress;
import com.mx.spring.netty.config.RuntimeClientConfig;
import com.mx.spring.netty.connection.ReconnectManager;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.mx.spring.netty.config.RuntimeClientConfig.CLIENT_CTX_KEY;
import static com.mx.spring.netty.config.RuntimeClientConfig.REMOTE_ADDRESS_KEY;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: netty客户端
 */
@Slf4j
public class NettyClient {

    private final RuntimeClientConfig config;

    private final EventLoopGroup workGroup = new NioEventLoopGroup();
    private final ReconnectManager reconnectManager;
    private volatile Bootstrap clientBootstrap;
    private List<RemoteAddress> remoteAddressesList;
    private volatile boolean connected = false;
    private volatile Channel currentChannel;
    @Getter
    private boolean reconnectEnabled = false;

    public NettyClient(RuntimeClientConfig config) {
        this.config = config;
        this.reconnectManager = new ReconnectManager(config.getReconnect().getInterval(), config.getReconnect().getMaxAttempts());
    }

    private List<RemoteAddress> getRemoteAddressList(List<String> remoteAddressStrList) {
        if (CollUtil.isEmpty(remoteAddressStrList)) {
            throw new IllegalArgumentException("请指定需要连接的服务地址（mx.netty.client.remoteAddress）");
        }
        List<RemoteAddress> list = new ArrayList<>();
        for (String remoteAddressStr : remoteAddressStrList) {
            String[] remoteAddressArr = remoteAddressStr.split(":");
            if (remoteAddressArr.length == 2) {
                list.add(new RemoteAddress(remoteAddressArr[0], Convert.toInt(remoteAddressArr[1])));
            }
        }
        return list;
    }


    public synchronized void init() {
        if (clientBootstrap != null) {
            return;
        }
        String name = config.getName();
        clientBootstrap = new Bootstrap();
        clientBootstrap.group(workGroup).channel(NioSocketChannel.class);
        config.getOptionConfig().clientOptionConfig(name, clientBootstrap);
        clientBootstrap.handler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel ch) {
                ChannelPipeline channelPipeline = ch.pipeline();
                channelPipeline.addLast(new LoggingHandler(LogLevel.INFO));
                if (config.getReaderIdleTime() != null && config.getWriterIdleTime() != null && config.getAllIdleTime() != null && config.getHeartHandler() != null) {
                    channelPipeline.addLast(new IdleStateHandler(config.getReaderIdleTime(), config.getWriterIdleTime(), config.getAllIdleTime()));
                }
                config.getHandlerConfig().clientHandlerConfig(name, channelPipeline);
                if (config.getHeartHandler() != null) {
                    channelPipeline.addLast(config.getHeartHandler());
                }
            }
        });
        reconnectEnabled = config.getReconnect().isEnabled();
        log.info("Netty client init success: {}", name);
    }

    private synchronized void doConnect(RemoteAddress remoteAddress, Map<String, Object> extras) {
        if (connected) {
            log.warn("Netty Client 已连接，忽略重复连接");
            return;
        }
        log.info(StrUtil.format("和ip:{},端口:{}服务进行连接", remoteAddress.getHost(), remoteAddress.getPort()));
        ChannelFuture cf = clientBootstrap.connect(remoteAddress.getHost(), remoteAddress.getPort());
        cf.addListener((ChannelFutureListener) future -> {
            if (!future.isSuccess()) {
                reconnect(remoteAddress, extras);
            } else {
                log.info("服务端连接成功...");
                currentChannel = future.channel();
                ClientContext clientContext = ClientContext.builder()
                        .clientId(config.getName())
                        .putExtras(extras)
                        .putExtra(REMOTE_ADDRESS_KEY, remoteAddress)
                        .build();
                future.channel().attr(CLIENT_CTX_KEY).set(clientContext);
                reconnectManager.reset();
                connected = true;
            }
        });
    }

    public void reconnect(RemoteAddress remoteAddress, Map<String, Object> extras) {
        if (reconnectManager.canReconnect()) {
            log.warn("连接失败，尝试重连...");
            reconnectManager.scheduleReconnect(workGroup.next(), () -> doConnect(remoteAddress, extras));
        } else {
            log.error("连接失败，且已达最大重试次数，停止重连");
        }
    }

    public void connect(Map<String, Object> extras) {
        if (CollUtil.isEmpty(remoteAddressesList)) {
            remoteAddressesList = getRemoteAddressList(config.getRemoteAddressList());
        }
        //启动客户端去连接服务器端
        for (RemoteAddress remoteAddress : remoteAddressesList) {
            ThreadUtil.execAsync(() -> doConnect(remoteAddress, extras));
        }
    }

    public void connect(RemoteAddress remoteAddress, Map<String, Object> extras) {
        ThreadUtil.execAsync(() -> doConnect(remoteAddress, extras));
    }

    public void connect() {
        if (CollUtil.isEmpty(remoteAddressesList)) {
            remoteAddressesList = getRemoteAddressList(config.getRemoteAddressList());
        }
        //启动客户端去连接服务器端
        for (RemoteAddress remoteAddress : remoteAddressesList) {
            ThreadUtil.execAsync(() -> doConnect(remoteAddress, null));
        }
    }

    public void connect(RemoteAddress remoteAddress) {
        ThreadUtil.execAsync(() -> doConnect(remoteAddress, null));
    }

    public void disconnect() {
        connected = false;
        if (currentChannel != null) {
            currentChannel.disconnect();
            currentChannel.close();
        }
        log.info(StrUtil.format("NettyClient[{}]已断开连接", config.getName()));
    }

    public void destroy() {
        //优雅退出，释放线程池
        workGroup.shutdownGracefully();
        clientBootstrap = null;
        connected = false;
        log.info("Netty Client 已停止");
    }

}
