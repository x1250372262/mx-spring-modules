package com.mx.spring.netty.manager;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.netty.bean.RemoteAddress;
import com.mx.spring.netty.config.RuntimeClientConfig;
import com.mx.spring.netty.impl.NettyClient;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
@Slf4j
@Component
public class NettyClientManager {

    private final Map<String, NettyClient> CLIENT_MAP = new ConcurrentHashMap<>();
    private final AtomicBoolean initialized = new AtomicBoolean(false);


    public NettyClientManager() {
    }

    public void initialize(List<RuntimeClientConfig> runtimeClientConfigs) {
        if (initialized.compareAndSet(false, true)) {
            for (RuntimeClientConfig clientConfig : runtimeClientConfigs) {
                String name = clientConfig.getName();
                if (CLIENT_MAP.containsKey(name)) {
                    log.warn(StrUtil.format("NettyClient[{}] 已初始化，忽略重复初始化", name));
                    continue;
                }
                try {
                    // 1. 先在外部完成耗时的 init 操作
                    NettyClient client = new NettyClient(clientConfig);
                    client.init();
                    // 2. 安全地放入并发 Map
                    CLIENT_MAP.put(name, client);
                    log.info("Netty Client [{}] initialized successfully.", name);
                } catch (Exception e) {
                    // 如果某个服务初始化失败，记录日志但不阻断其他服务的初始化
                    log.error("Netty Client [{}] init failed!", name, e);
                }
            }
        }
    }

    public void connect(String name, ChannelHandlerContext context, Map<String, Object> extras) {
        InetSocketAddress ipSocket = (InetSocketAddress) context.channel().remoteAddress();
        int port = ipSocket.getPort();
        String host = ipSocket.getHostString();
        connect(name, new RemoteAddress(host, port), extras);
    }

    public void connect(String name, RemoteAddress remoteAddress, Map<String, Object> extras) {
        NettyClient nettyClient = CLIENT_MAP.get(name);
        if (nettyClient == null) {
            log.error(StrUtil.format("NettyClient[{}] 没有初始化，请先初始化", name));
            return;
        }
        try {
            nettyClient.connect(remoteAddress, extras);
        } catch (Exception e) {
            log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
        }
    }

    public void connect(String name, Map<String, Object> extras) {
        NettyClient nettyClient = CLIENT_MAP.get(name);
        if (nettyClient == null) {
            log.error(StrUtil.format("NettyClient[{}] 没有初始化，请先初始化", name));
            return;
        }
        try {
            nettyClient.connect(extras);
        } catch (Exception e) {
            log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
        }
    }

    public void connect(String name, RemoteAddress remoteAddress) {
        NettyClient nettyClient = CLIENT_MAP.get(name);
        if (nettyClient == null) {
            log.error(StrUtil.format("NettyClient[{}] 没有初始化，请先初始化", name));
            return;
        }
        try {
            nettyClient.connect(remoteAddress);
        } catch (Exception e) {
            log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
        }
    }

    public void connect(String name) {
        NettyClient nettyClient = CLIENT_MAP.get(name);
        if (nettyClient == null) {
            log.error(StrUtil.format("NettyClient[{}] 没有初始化，请先初始化", name));
            return;
        }
        try {
            nettyClient.connect();
        } catch (Exception e) {
            log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
        }
    }

    public void connectAll() {
        CLIENT_MAP.forEach((name, nettyClient) -> {
            try {
                nettyClient.connect();
            } catch (Exception e) {
                log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
            }
        });
    }


    public void connectAll(ChannelHandlerContext context, Map<String, Map<String, Object>> extrasMap) {
        InetSocketAddress ipSocket = (InetSocketAddress) context.channel().remoteAddress();
        int port = ipSocket.getPort();
        String host = ipSocket.getHostString();
        connectAll(new RemoteAddress(host, port), extrasMap);
    }

    public void connectAll(RemoteAddress remoteAddress, Map<String, Map<String, Object>> extrasMap) {
        CLIENT_MAP.forEach((name, nettyClient) -> {
            try {
                Map<String, Object> extras = extrasMap != null ? extrasMap.get(name) : new HashMap<>();
                nettyClient.connect(remoteAddress, extras);
            } catch (Exception e) {
                log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
            }
        });
    }

    public void connectAll(Map<String, Map<String, Object>> extrasMap) {
        CLIENT_MAP.forEach((name, nettyClient) -> {
            try {
                Map<String, Object> extras = extrasMap != null ? extrasMap.get(name) : new HashMap<>();
                nettyClient.connect(extras);
            } catch (Exception e) {
                log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
            }
        });
    }


    public void disconnect(String name) {
        NettyClient nettyClient = CLIENT_MAP.get(name);
        if (nettyClient != null) {
            nettyClient.disconnect();
        }
    }

    public void disconnectAll() {
        CLIENT_MAP.forEach((name, nettyClient) -> nettyClient.disconnect());
    }

    public void destroy(String name) {
        NettyClient nettyClient = CLIENT_MAP.get(name);
        if (nettyClient != null) {
            nettyClient.destroy();
        }
    }

    public void destroyAll() {
        CLIENT_MAP.forEach((name, nettyClient) -> nettyClient.destroy());
    }

    public void reconnect(String name, RemoteAddress remoteAddress, Map<String, Object> extras) {
        NettyClient nettyClient = CLIENT_MAP.get(name);
        if (nettyClient == null) {
            log.error(StrUtil.format("NettyClient[{}] 没有初始化，请先初始化", name));
            return;
        }
        if (!nettyClient.isReconnectEnabled()) {
            return;
        }
        try {
            nettyClient.disconnect();
            nettyClient.reconnect(remoteAddress, extras);
        } catch (Exception e) {
            log.error(StrUtil.format("NettyClient[{}] 连接失败", name), e);
        }
    }
}
