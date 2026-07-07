package com.mx.spring.netty.manager;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.netty.NettyEvent;
import com.mx.spring.netty.config.RuntimeServerConfig;
import com.mx.spring.netty.impl.NettyServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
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
public class NettyServerManager {

    private final Map<String, NettyServer> SERVER_MAP = new ConcurrentHashMap<>();
    private final AtomicBoolean initialized = new AtomicBoolean(false);
    private final ApplicationEventPublisher publisher;

    public NettyServerManager(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void initialize(List<RuntimeServerConfig> runtimeServerConfigs) {
        if (initialized.compareAndSet(false, true)) {
            for (RuntimeServerConfig runtimeServerConfig : runtimeServerConfigs) {
                String name = runtimeServerConfig.getName();
                if (SERVER_MAP.containsKey(name)) {
                    log.warn(StrUtil.format("NettyServer[{}] 已初始化，忽略重复初始化", name));
                    continue;
                }
                try {
                    // 1. 先在外部完成耗时的 init 操作
                    NettyServer server = new NettyServer(runtimeServerConfig);
                    server.init();
                    // 2. 安全地放入并发 Map
                    SERVER_MAP.put(name, server);
                    log.info("Netty Server [{}] initialized successfully.", name);
                    publisher.publishEvent(new NettyEvent(NettyServerManager.this, NettyEvent.Type.SERVER_INIT_SUCCESS,runtimeServerConfig));
                } catch (Exception e) {
                    // 如果某个服务初始化失败，记录日志但不阻断其他服务的初始化
                    log.error("Netty Server [{}] init failed!", name, e);
                    publisher.publishEvent(new NettyEvent(NettyServerManager.this, NettyEvent.Type.SERVER_INIT_FAILED,runtimeServerConfig));
                }
            }
            publisher.publishEvent(new NettyEvent(NettyServerManager.this, NettyEvent.Type.SERVER_INIT_ALL_SUCCESS));
        }
    }

    public void start(String name) {
        NettyServer server = SERVER_MAP.get(name);
        if (server == null) {
            throw new MxException("NettyServer[" + name + "] not found");
        }
        try {
            server.start();
        } catch (Exception e) {
            throw new MxException("NettyServer[" + name + "] start failed", e);
        }
    }

    public void startAll() {
        SERVER_MAP.forEach((name, server) -> {
            try {
                server.start();
            } catch (Exception e) {
                throw new MxException("NettyServer[" + name + "] start failed", e);
            }
        });
    }

    public void stop(String name) {
        NettyServer server = SERVER_MAP.get(name);
        if (server != null) {
            server.stop();
        }
    }

    public void stopAll() {
        new ArrayList<>(SERVER_MAP.keySet()).forEach(this::stop);
    }
}