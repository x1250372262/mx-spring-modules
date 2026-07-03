package com.mx.spring.netty.websocket;

import cn.hutool.core.collection.CollUtil;
import com.mx.spring.netty.annotation.MxWebsocket;
import com.mx.spring.netty.config.RuntimeWebsocketConfig;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description:
 */
@Slf4j
public class MappingHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    public static final Map<String, IMxWebsocketHandler> URI_HANDLER_MAP = new ConcurrentHashMap<>();
    public static final Map<String, IMxWebsocketHandler> ID_HANDLER_MAP = new ConcurrentHashMap<>();
    private static final String UPGRADE_VALUE = "websocket";
    private final RuntimeWebsocketConfig WEBSOCKET_CONFIG;

    public MappingHandler(RuntimeWebsocketConfig websocketConfig) {
        WEBSOCKET_CONFIG = websocketConfig;
        List<Class<? extends IMxWebsocketHandler>> mxWebsocketList = websocketConfig.getHandlerConfig().websocketHandlerConfig(websocketConfig.getName());
        if (CollUtil.isEmpty(mxWebsocketList)) {
            throw new RuntimeException("请至少指定一个 websocket handler ");
        }
        String mapping = WEBSOCKET_CONFIG.getMapping();
        for (Class<?> clazz : mxWebsocketList) {
            MxWebsocket mxWebsocket = clazz.getAnnotation(MxWebsocket.class);
            URI_HANDLER_MAP.put(mapping + mxWebsocket.mapping(), createHandlerInstance(clazz));
        }
    }

    private static IMxWebsocketHandler createHandlerInstance(Class<?> clazz) {
        try {
            return (IMxWebsocketHandler) clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("无法实例化 WebSocket Handler: " + clazz.getName(), e);
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        String id = ctx.channel().id().asShortText();
        IMxWebsocketHandler endpoint = ID_HANDLER_MAP.get(id);
        if (endpoint != null) {
            endpoint.onMessage(ctx, msg);
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof FullHttpRequest request) {
            String uri = request.uri();
            String upgrade = request.headers().get("Upgrade");
            if (upgrade == null || upgrade.trim().isEmpty() || !UPGRADE_VALUE.equalsIgnoreCase(upgrade)) {
                ctx.close();
            } else {
                String pathPrefix = WEBSOCKET_CONFIG.getMapping();
                if (!uri.startsWith(pathPrefix)) {
                    log.error("url {} 格式错误", uri);
                    notFoundError(ctx);
                } else {
                    IMxWebsocketHandler endpoint = URI_HANDLER_MAP.get(uri);
                    if (endpoint == null) {
                        log.error("url {} 没有对应的处理器", uri);
                        notFoundError(ctx);
                    } else {
                        super.channelRead(ctx, msg);
                        String id = ctx.channel().id().asShortText();
                        ID_HANDLER_MAP.put(id, endpoint);
                        endpoint.onOpen(ctx);
                    }
                }
            }
        } else {
            super.channelRead(ctx, msg);
        }

    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        super.handlerAdded(ctx);
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        String id = ctx.channel().id().asShortText();
        IMxWebsocketHandler endpoint = ID_HANDLER_MAP.get(id);
        if (endpoint != null) {
            endpoint.onClose(ctx);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        String id = ctx.channel().id().asShortText();
        IMxWebsocketHandler endpoint = ID_HANDLER_MAP.get(id);
        if (endpoint != null) {
            endpoint.onError(ctx, cause);
        }
    }

    private void notFoundError(ChannelHandlerContext ctx) {
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.NOT_FOUND);
        ctx.writeAndFlush(response);
    }

}
