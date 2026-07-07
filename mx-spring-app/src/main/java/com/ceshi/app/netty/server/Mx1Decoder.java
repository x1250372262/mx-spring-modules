package com.ceshi.app.netty.server;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.string.StringDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2022/7/25.
 * @Time: 15:24.
 * @Description: Netty服务端 9999 解码器
 * 设备 与 Netty 的协议处理
 */
@Component
@Slf4j
public class Mx1Decoder extends StringDecoder {



    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) throws Exception {
        String message = ByteBufUtil.hexDump(msg);
        log.info(message);
        out.add(message);
    }
}
