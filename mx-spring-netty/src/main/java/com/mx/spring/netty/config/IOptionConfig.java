package com.mx.spring.netty.config;

import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description:
 */
public interface IOptionConfig {

    /**
     * 配置服务端option
     *
     * @param name
     * @param serverBootstrap
     */
    void serverOptionConfig(String name, ServerBootstrap serverBootstrap);

    /**
     * 配置客户端option
     *
     * @param name
     * @param bootstrap
     */
    void clientOptionConfig(String name, Bootstrap bootstrap);


    /**
     * 配置ws option
     *
     * @param name
     * @param serverBootstrap
     */
    void wsOptionConfig(String name, ServerBootstrap serverBootstrap);

}
