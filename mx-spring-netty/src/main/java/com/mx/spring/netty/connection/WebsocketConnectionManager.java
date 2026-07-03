package com.mx.spring.netty.connection;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
public class WebsocketConnectionManager extends AbstractConnectionManager {

    private static final WebsocketConnectionManager INSTANCE = new WebsocketConnectionManager();

    public static WebsocketConnectionManager getInstance() {
        return INSTANCE;
    }
}
