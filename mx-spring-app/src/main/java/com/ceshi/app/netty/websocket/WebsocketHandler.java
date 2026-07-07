package com.ceshi.app.netty.websocket;

import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.netty.annotation.MxWebsocket;
import com.mx.spring.netty.websocket.AbstractWebsocketHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @Author: MaHaoYu.
 * @Create: 2025/3/10 8:52
 * @Description: 默认websocket连接
 */
@Component
@Slf4j
@MxWebsocket(mapping = "/test")
public class WebsocketHandler extends AbstractWebsocketHandler {

    @Override
    public void onMessage(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        String webSocketMsgStr = msg.text();
        if (StringUtils.isBlank(webSocketMsgStr)) {
            log.warn("[Websocket] 收到空消息，关闭连接");
            return;
        }
        log.info("[Websocket] 收到消息：" + JSON.toJSONString(msg));
        ctx.writeAndFlush(new TextWebSocketFrame("111"));
    }


    @Override
    public void onClose(ChannelHandlerContext ctx) throws Exception {
        ctx.close();
        log.info("[Websocket] 通道关闭");
    }

}
