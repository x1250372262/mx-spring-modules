package com.mx.spring.redis.pubsub;

import com.mx.spring.dev.support.json.JSON;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.Topic;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/20.
 * @Description: Redis Pub/Sub 订阅发布操作封装
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisPubSubOps {

    private final StringRedisTemplate redisTemplate;
    private final RedisConnectionFactory connectionFactory;

    private volatile RedisMessageListenerContainer container;
    @Getter
    private volatile boolean running = false;

    /**
     * handler -> Spring MessageListener 适配器
     */
    private final Map<RedisMessageHandler, MessageListener> adapterMap = new ConcurrentHashMap<>();

    /**
     * 记录每个适配器订阅了哪些频道，用于精确取消订阅
     */
    private final Map<MessageListener, Set<String>> listenerChannels = new ConcurrentHashMap<>();

    // ================= 发布 =================

    /**
     * 发布原始字符串消息
     */
    public void publish(String channel, String message) {
        redisTemplate.convertAndSend(channel, message);
    }

    /**
     * 发布消息（对象会被 JSON 序列化为字符串后发送）
     */
    public void publishJson(String channel, Object value) {
        String json = JSON.toJSONString(value);
        if (redisTemplate.getConnectionFactory() != null) {
            redisTemplate.getConnectionFactory().getConnection()
                    .publish(channel.getBytes(StandardCharsets.UTF_8), json.getBytes(StandardCharsets.UTF_8));
        }
    }

    // ================= 订阅 =================

    /**
     * 订阅单个频道
     */
    public void subscribe(String channel, RedisMessageHandler handler) {
        subscribe(Collections.singletonList(channel), handler);
    }

    /**
     * 批量订阅多个频道
     */
    public void subscribe(Collection<String> channels, RedisMessageHandler handler) {
        if (!running) {
            throw new IllegalStateException("Pub/Sub listener container is not running.");
        }
        MessageListener adapter = adapterMap.computeIfAbsent(handler, h ->
                (message, pattern) -> h.onMessage(
                        new String(message.getChannel(), StandardCharsets.UTF_8),
                        new String(message.getBody(), StandardCharsets.UTF_8)
                ));
        Set<String> channelSet = listenerChannels.computeIfAbsent(adapter, k -> ConcurrentHashMap.newKeySet());
        for (String channel : channels) {
            if (channelSet.add(channel)) {
                container.addMessageListener(adapter, new ChannelTopic(channel));
            }
        }
    }

    // ================= 取消订阅 =================

    /**
     * 取消指定频道订阅
     */
    public void unsubscribe(String channel, RedisMessageHandler handler) {
        unsubscribe(Collections.singletonList(channel), handler);
    }

    /**
     * 批量取消频道订阅
     */
    public void unsubscribe(Collection<String> channels, RedisMessageHandler handler) {
        MessageListener adapter = adapterMap.get(handler);
        if (adapter == null) {
            return;
        }
        Set<String> channelSet = listenerChannels.get(adapter);
        if (channelSet == null) {
            return;
        }
        List<Topic> topics = new ArrayList<>();
        for (String channel : channels) {
            if (channelSet.remove(channel)) {
                topics.add(new ChannelTopic(channel));
            }
        }
        if (!topics.isEmpty()) {
            container.removeMessageListener(adapter, topics);
        }
        if (channelSet.isEmpty()) {
            listenerChannels.remove(adapter);
            adapterMap.remove(handler);
        }
    }

    /**
     * 取消某个 handler 的所有订阅
     */
    public void unsubscribeAll(RedisMessageHandler handler) {
        MessageListener adapter = adapterMap.remove(handler);
        if (adapter == null) {
            return;
        }
        Set<String> channelSet = listenerChannels.remove(adapter);
        if (channelSet != null && !channelSet.isEmpty()) {
            List<Topic> topics = new ArrayList<>();
            for (String channel : channelSet) {
                topics.add(new ChannelTopic(channel));
            }
            container.removeMessageListener(adapter, topics);
        }
    }

    // ================= 生命周期管理（手动控制） =================

    /**
     * 启动 listener container（订阅前必须先调用）
     */
    public void start() {
        if (running) {
            return;
        }
        this.container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.afterPropertiesSet();
        container.start();
        this.running = true;
        log.info("Redis Pub/Sub listener container 已启动");
    }

    /**
     * 停止 listener container
     */
    public void stop() {
        if (!running) {
            return;
        }
        this.running = false;
        if (this.container != null) {
            this.container.stop();
            try {
                this.container.destroy();
            } catch (Exception e) {
                log.warn("Redis Pub/Sub listener container 销毁异常", e);
            }
        }
        listenerChannels.clear();
        adapterMap.clear();
        log.info("Redis Pub/Sub listener container 已停止");
    }

}
