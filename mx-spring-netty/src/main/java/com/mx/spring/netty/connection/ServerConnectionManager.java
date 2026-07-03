package com.mx.spring.netty.connection;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
public class ServerConnectionManager extends AbstractConnectionManager {

    private static final ServerConnectionManager INSTANCE = new ServerConnectionManager();

    public static ServerConnectionManager getInstance() {
        return INSTANCE;
    }
}
