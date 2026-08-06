package com.mx.spring.redis.stream;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/6.
 * @Time: 10:00.
 * @Description: Redis Stream 操作封装
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisStreamOps implements SmartLifecycle {
    private final StringRedisTemplate redisTemplate;
    private final RedisConnectionFactory connectionFactory;

    private volatile StreamMessageListenerContainer<String, MapRecord<String, String, String>> container;
    private volatile boolean running = false;

    // ================= 发送消息 =================

    public RecordId send(String streamKey, Map<String, String> body) {
        return redisTemplate.opsForStream().add(
                StreamRecords.string(body).withStreamKey(streamKey)
        );
    }

    // ================= 确认消息 =================

    public Long ack(String streamKey, String groupName, RecordId... recordIds) {
        return redisTemplate.opsForStream().acknowledge(streamKey, groupName, recordIds);
    }

    // ================= 消费组管理 =================

    public void createGroup(String streamKey, String groupName) {
        try {
            redisTemplate.opsForStream().createGroup(streamKey, groupName);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("BUSYGROUP")) {
                log.debug("消费组已存在: streamKey={}, groupName={}", streamKey, groupName);
                return;
            }
            throw new RuntimeException("创建消费组失败: " + streamKey, e);
        }
    }

    // ================= 消费消息 =================

    /**
     * 注册监听器（push 模式，适合长期运行的消费者）
     */
    public void addListener(String streamKey, String groupName, String consumerName,
                            StreamListener<String, MapRecord<String, String, String>> listener) {
        if (container == null || !running) {
            throw new IllegalStateException("Stream listener container is not running.");
        }

        createGroup(streamKey, groupName);

        container.receive(
                Consumer.from(groupName, consumerName),
                StreamOffset.create(streamKey, ReadOffset.lastConsumed()),
                listener
        );
    }


    public Long delete(String streamKey, RecordId... recordIds) {
        return redisTemplate.opsForStream().delete(streamKey, recordIds);
    }

    public Long len(String streamKey) {
        return redisTemplate.opsForStream().size(streamKey);
    }

    public Long trim(String streamKey, long maxLen) {
        return redisTemplate.opsForStream().trim(streamKey, maxLen);
    }


    /**
     * 获取 Pending 消息概要（总数、最早ID、各消费者数量）
     */
    public PendingMessagesSummary pending(String streamKey, String groupName) {
        return redisTemplate.opsForStream().pending(streamKey, groupName);
    }

    /**
     * 获取 Pending 消息详情（用于获取待认领的消息 ID）
     */
    public PendingMessages pending(String streamKey, String groupName,
                                   Range<String> range, long count) {
        return redisTemplate.opsForStream().pending(streamKey, groupName, range, count);
    }


    // ================= SmartLifecycle =================

    @Override
    public void start() {
        if (running) {
            return;
        }
        StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
                StreamMessageListenerContainer.StreamMessageListenerContainerOptions.builder()
                        .pollTimeout(Duration.ofSeconds(2))
                        .build();

        this.container = StreamMessageListenerContainer.create(connectionFactory, options);
        this.container.start();
        this.running = true;
    }

    @Override
    public void stop() {
        if (!running) {
            return;
        }
        this.running = false;
        if (this.container != null) {
            this.container.stop();
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
