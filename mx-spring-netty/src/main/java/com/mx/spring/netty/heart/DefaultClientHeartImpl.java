package com.mx.spring.netty.heart;

import cn.hutool.extra.spring.SpringUtil;
import com.mx.spring.netty.bean.ClientContext;
import com.mx.spring.netty.bean.RemoteAddress;
import com.mx.spring.netty.manager.NettyClientManager;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;

import static com.mx.spring.netty.config.RuntimeClientConfig.CLIENT_CTX_KEY;
import static com.mx.spring.netty.config.RuntimeClientConfig.REMOTE_ADDRESS_KEY;


/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
@ChannelHandler.Sharable
@Slf4j
public class DefaultClientHeartImpl extends AbstractHeartBeatHandler {

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.warn("连接断开");
        ClientContext clientContext = ctx.channel().attr(CLIENT_CTX_KEY).get();
        if (clientContext == null) {
            return;
        }
        log.warn("准备重连...");
        RemoteAddress remoteAddress = (RemoteAddress) clientContext.getExtra(REMOTE_ADDRESS_KEY);
        if (remoteAddress == null) {
            log.warn("找不到重连地址，取消重连");
            return;
        }
        SpringUtil.getBean(NettyClientManager.class).reconnect(clientContext.getClientId(), remoteAddress, clientContext.getAllExtras());
        super.channelInactive(ctx);
    }
}
