package com.mx.spring.netty.manager;

import com.mx.spring.netty.config.RuntimeWebsocketConfig;
import com.mx.spring.netty.impl.NettyWebsocket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
@Slf4j
@Component
public class NettyWebsocketManager {

    private NettyWebsocket nettyWebsocket;
    private final AtomicBoolean initialized = new AtomicBoolean(false);


    public NettyWebsocketManager() {
    }


    public void initialize(RuntimeWebsocketConfig runtimeWebsocketConfig) {
        if (initialized.compareAndSet(false, true)) {
            if (nettyWebsocket != null) {
                log.warn("NettyWebsocket已初始化，忽略重复初始化");
                return;
            }
            String name = runtimeWebsocketConfig.getName();
            try {
                // 1. 先在外部完成耗时的 init 操作
                nettyWebsocket = new NettyWebsocket(runtimeWebsocketConfig);
                nettyWebsocket.init();
                log.info("Netty Server [{}] initialized successfully.", name);
            } catch (Exception e) {
                // 如果某个服务初始化失败，记录日志但不阻断其他服务的初始化
                log.error("Netty Server [{}] init failed!", name, e);
            }
        }
    }

    public void start() {
        if (nettyWebsocket == null) {
            log.warn("NettyWebsocket没有初始化，请先初始化");
            return;
        }
        try {
            nettyWebsocket.start();
        } catch (Exception e) {
            log.error("NettyWebsocket启动失败", e);
        }
    }


    public void stop() {
        if (nettyWebsocket != null) {
            nettyWebsocket.stop();
        }
    }
}
