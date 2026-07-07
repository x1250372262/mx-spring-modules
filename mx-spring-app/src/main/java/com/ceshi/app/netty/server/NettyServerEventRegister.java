package com.ceshi.app.netty.server;

import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.netty.Netty;
import com.mx.spring.netty.NettyEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.ApplicationContextEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/6.
 * @Time: 17:28.
 * @Description:
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NettyServerEventRegister {

    private final Netty netty;

    @Async
    @EventListener(NettyEvent.class)
    public void saveSysLog(NettyEvent event) {
        if (Objects.requireNonNull(event.getType()) == NettyEvent.Type.SERVER_INIT_ALL_SUCCESS) {
            log.info("netty初始化成功");
            netty.serverManager().startAll();
        }else if (Objects.requireNonNull(event.getType()) == NettyEvent.Type.SERVER_INIT_SUCCESS){
            log.info("netty初始化成功:" + JSON.toJSONString(event.getConfig()));
        }else if (Objects.requireNonNull(event.getType()) == NettyEvent.Type.SERVER_INIT_FAILED){
            log.info("netty初始化失败`:" + JSON.toJSONString(event.getConfig()));
        }else if (Objects.requireNonNull(event.getType()) == NettyEvent.Type.WEBSOCKET_INIT_FAILED){
            log.info("netty websocket初始化失败`:" + JSON.toJSONString(event.getConfig()));
        }else if (Objects.requireNonNull(event.getType()) == NettyEvent.Type.WEBSOCKET_INIT_SUCCESS) {
            log.info("netty websocket初始化成功`:" + JSON.toJSONString(event.getConfig()));
            netty.websocketManager().start();
        }
    }
}
