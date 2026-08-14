package com.mx.spring.jdbc.queue;

import com.mx.spring.jdbc.queue.impl.BaseQueue;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 队列管理器：管理 MySQL 和 ClickHouse 两个队列，提供配置、启动、停止、推送的统一入口。
 * <p>
 * 使用方式：
 * <pre>
 * // 启动队列（可自定义参数）
 * queueManager.startMysql(1, 10000);
 * queueManager.startClickHouse(200, 50000);
 *
 * // 推送消息
 * queueManager.push(StoreType.MYSQL, QueueMessage.add(entity, mapper));
 * queueManager.push(StoreType.CLICKHOUSE, QueueMessage.add(entity, mapper));
 * </pre>
 *
 * @Author: xujianpeng.
 * @Date 2026/8/13.
 * @Description: 队列管理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QueueManager {

    private final IQueueConsume iQueueConsume;

    private BaseQueue mysqlQueue;

    private BaseQueue ckQueue;

    /**
     * 启动 MySQL 队列。
     *
     * @param batchSize 每批消费条数，建议 1
     * @param capacity  队列容量
     * @return MySQL 队列实例
     */
    public BaseQueue startMysql(int batchSize, int capacity) {
        if (mysqlQueue != null) {
            log.warn("[queue] MySQL 队列已启动，忽略重复启动");
            return mysqlQueue;
        }
        mysqlQueue = new BaseQueue("MYSQL", iQueueConsume).configure(batchSize, capacity);
        mysqlQueue.start();
        return mysqlQueue;
    }

    /**
     * 启动 ClickHouse 队列。
     *
     * @param batchSize 每批消费条数，建议 200+
     * @param capacity  队列容量
     * @return ClickHouse 队列实例
     */
    public BaseQueue startClickHouse(int batchSize, int capacity) {
        if (ckQueue != null) {
            log.warn("[queue] ClickHouse 队列已启动，忽略重复启动");
            return ckQueue;
        }
        ckQueue = new BaseQueue("CLICKHOUSE", iQueueConsume).configure(batchSize, capacity);
        ckQueue.start();
        return ckQueue;
    }

    /**
     * 推送消息到指定存储类型的队列。
     *
     * @param storeType 存储类型
     * @param message   队列消息
     */
    public void push(StoreType storeType, QueueMessage<?> message) {
        if (message == null || !message.check()) {
            log.warn("[queue] 推送参数非法，消息被丢弃");
            return;
        }
        BaseQueue queue = (storeType == StoreType.MYSQL) ? mysqlQueue : ckQueue;
        if (queue == null) {
            log.error("[queue] {} 队列未启动，消息被丢弃: {}", storeType, message);
            return;
        }
        queue.offer(message);
    }

    /**
     * 停止所有队列。
     */
    @PreDestroy
    public void stopAll() {
        if (mysqlQueue != null) {
            mysqlQueue.stop();
        }
        if (ckQueue != null) {
            ckQueue.stop();
        }
    }
}
