package com.ceshi.app.netty.server;

import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ceshi.app.mapper.IProductMapper;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.netty.Netty;
import com.mx.spring.netty.connection.ServerConnectionManager;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * @Author: MaHaoYu.
 * @Create: 2025/6/3 16:56
 * @Description: Netty服务端 9999 处理器 数据处理
 */
@Component
@Slf4j
@ChannelHandler.Sharable
public class Mx1Handler extends ChannelInboundHandlerAdapter {

    @Autowired
    private IProductMapper iProductMapper;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        log.info("测试:"+JSON.toJSONString(msg));
        String json = JSON.toJSONString(iProductMapper.findAll("", Page.of(1,10)));
        log.info(json);
        ServerConnectionManager.getInstance().add("1",ctx);
        ServerConnectionManager.getInstance().sendStrAsBuffer("1",json);
    }

}
