package com.mx.spring.netty;

import cn.hutool.core.collection.CollUtil;
import com.mx.spring.netty.config.*;
import com.mx.spring.netty.manager.NettyClientManager;
import com.mx.spring.netty.manager.NettyServerManager;
import com.mx.spring.netty.manager.NettyWebsocketManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Netty implements SmartLifecycle {

    private final NettyServerConfig serverConfig;
    private final NettyClientConfig clientConfig;
    private final NettyWebsocketConfig websocketConfig;
    private final IOptionConfig iOptionConfig;
    private final IHandlerConfig iHandlerConfig;
    private final NettyServerManager serverManager;
    private final NettyClientManager clientManager;
    private final NettyWebsocketManager websocketManager;

    private volatile boolean initialized;

    // ======================== 初始化（SmartLifecycle 自动调用） ========================

    @Override
    public void start() {
        if (initialized) {
            return;
        }
        // 初始化服务端
        Map<String, NettyServerConfig.ServerConfig> serverConfigMap = serverConfig.getServers();
        if (serverConfig.isEnabled() && CollUtil.isNotEmpty(serverConfigMap)) {
            List<RuntimeServerConfig> runtimeServerConfigs = new ArrayList<>();
            for (Map.Entry<String, NettyServerConfig.ServerConfig> entry : serverConfigMap.entrySet()) {
                runtimeServerConfigs.add(RuntimeServerConfig.buildFrom(entry.getKey(), entry.getValue(), iOptionConfig, iHandlerConfig));
            }
            if (CollUtil.isNotEmpty(runtimeServerConfigs)) {
                serverManager.initialize(runtimeServerConfigs);
            }
        }

        // 初始化客户端
        Map<String, NettyClientConfig.ClientConfig> clientConfigMap = clientConfig.getClients();
        if (clientConfig.isEnabled() && CollUtil.isNotEmpty(clientConfigMap)) {
            List<RuntimeClientConfig> runtimeClientConfigs = new ArrayList<>();
            for (Map.Entry<String, NettyClientConfig.ClientConfig> entry : clientConfigMap.entrySet()) {
                runtimeClientConfigs.add(RuntimeClientConfig.buildFrom(entry.getKey(), entry.getValue(), iOptionConfig, iHandlerConfig));
            }
            if (CollUtil.isNotEmpty(runtimeClientConfigs)) {
                clientManager.initialize(runtimeClientConfigs);
            }
        }

        // 初始化ws
        if (websocketConfig.isEnabled()) {
            RuntimeWebsocketConfig wsConfig = RuntimeWebsocketConfig.buildFrom(websocketConfig, iOptionConfig, iHandlerConfig);
            websocketManager.initialize(wsConfig);
        }
        initialized = true;
        log.info("mx-spring-netty 初始化成功");
    }

    @Override
    public void stop() {
        serverManager.stopAll();
        clientManager.destroyAll();
        websocketManager.stop();
        initialized = false;
    }

    @Override
    public boolean isRunning() {
        return initialized;
    }

    // ======================== 对外暴露 ========================

    public NettyServerManager serverManager() {
        return serverManager;
    }

    public NettyClientManager clientManager() {
        return clientManager;
    }

    public NettyWebsocketManager websocketManager() {
        return websocketManager;
    }
}
