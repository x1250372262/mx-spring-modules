package com.mx.spring.netty.config.impl;

import com.mx.spring.netty.config.IOptionConfig;
import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelOption;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description:
 */
@Component
@ConditionalOnMissingBean(IOptionConfig.class)
public class DefaultOptionConfigImpl implements IOptionConfig {

    @Override
    public void serverOptionConfig(String name, ServerBootstrap serverBootstrap) {
        serverBootstrap
                // TCP连接的最大等待队列数
                .option(ChannelOption.SO_BACKLOG, 128)
                // 允许重复绑定地址
                .option(ChannelOption.SO_REUSEADDR, true)
                // 接收缓冲区大小
                .option(ChannelOption.SO_RCVBUF, 1024 * 1024)
                // 关闭 Nagle 算法，降低延迟
                .childOption(ChannelOption.TCP_NODELAY, true)
                // 保持连接，避免 NAT 清理连接
                .childOption(ChannelOption.SO_KEEPALIVE, true)
                // 接收缓冲区大小
                .childOption(ChannelOption.SO_RCVBUF, 1024 * 1024)
                // 发送缓冲区大小
                .childOption(ChannelOption.SO_SNDBUF, 1024 * 1024)
                // 防止 TIME_WAIT 状态端口不能重用
                .childOption(ChannelOption.SO_REUSEADDR, true);
    }

    @Override
    public void clientOptionConfig(String name, Bootstrap bootstrap) {
        bootstrap
                // 关闭 Nagle 算法
                .option(ChannelOption.TCP_NODELAY, true)
                // 保持连接
                .option(ChannelOption.SO_KEEPALIVE, true)
                // 接收缓冲区
                .option(ChannelOption.SO_RCVBUF, 1024 * 1024)
                // 发送缓冲区
                .option(ChannelOption.SO_SNDBUF, 1024 * 1024)
                .option(ChannelOption.SO_REUSEADDR, true);
    }

    @Override
    public void wsOptionConfig(String name, ServerBootstrap serverBootstrap) {
        serverBootstrap.option(ChannelOption.SO_BACKLOG, 128)
                .option(ChannelOption.SO_REUSEADDR, true)
                .option(ChannelOption.SO_RCVBUF, 1024 * 1024)

                .childOption(ChannelOption.TCP_NODELAY, true)
                .childOption(ChannelOption.SO_KEEPALIVE, true)
                .childOption(ChannelOption.SO_REUSEADDR, true)
                .childOption(ChannelOption.SO_RCVBUF, 1024 * 1024)
                .childOption(ChannelOption.SO_SNDBUF, 1024 * 1024);
    }
}
