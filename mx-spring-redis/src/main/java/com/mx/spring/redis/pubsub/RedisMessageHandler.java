package com.mx.spring.redis.pubsub;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/20.
 * @Description: Redis Pub/Sub 消息回调接口
 */
@FunctionalInterface
public interface RedisMessageHandler {

    /**
     * 收到消息时的回调
     *
     * @param channel 消息来源频道
     * @param body    消息内容（字符串）
     */
    void onMessage(String channel, String body);
}
