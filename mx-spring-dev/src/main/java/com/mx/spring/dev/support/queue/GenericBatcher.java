package com.mx.spring.dev.support.queue;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/17.
 * @Time: 14:01.
 * @Description: 泛型批量聚合器，配合 Spring Bean 注入实现类型安全的队列分发。
 * <p>
 * 核心机制：
 * 1. 构造器只初始化参数，不调度线程，需手动调用 {@link #start()} 启动
 * 2. offer() 入队，队列满时拒绝并打印告警
 * 3. 定时 flush 循环 drainTo 直到队列为空，处理积压
 * 4. 支持 Spring 容器销毁时优雅关闭（flush 剩余数据 + 停线程池）
 */
public class GenericBatcher<T> {

    private static final Logger log = LoggerFactory.getLogger(GenericBatcher.class);

    private final String name;
    private final BlockingQueue<T> queue;
    private final int batchSize;
    private final long maxWaitMs;
    private final Consumer<List<T>> sink;
    private final AtomicBoolean started = new AtomicBoolean(false);
    private final AtomicBoolean shutdown = new AtomicBoolean(false);
    private ScheduledExecutorService scheduler;

    /**
     * @param name      批次器名称，用于日志区分
     * @param capacity  队列容量
     * @param batchSize 每批消费条数
     * @param maxWaitMs 最大等待时间（毫秒），到期强制 flush
     * @param sink      消费回调，接收一批数据
     */
    public GenericBatcher(String name, int capacity, int batchSize, long maxWaitMs, Consumer<List<T>> sink) {
        this.name = name;
        this.queue = new ArrayBlockingQueue<>(capacity);
        this.batchSize = batchSize;
        this.maxWaitMs = maxWaitMs;
        this.sink = sink;
    }

    /**
     * 手动启动调度器，开始定时 flush
     * 未调用此方法时，不会创建调度线程，offer() 的数据会积压在队列中等待启动后统一消费
     */
    public void start() {
        if (!started.compareAndSet(false, true)) {
            log.warn("[{}] GenericBatcher 已启动，无需重复调用", name);
            return;
        }
        this.scheduler = new ScheduledThreadPoolExecutor(1, r -> {
            Thread t = new Thread(r, "batcher-" + name);
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::flush, maxWaitMs, maxWaitMs, TimeUnit.MILLISECONDS);
        log.info("[{}] GenericBatcher 启动: batchSize={}, maxWaitMs={}", name, batchSize, maxWaitMs);
    }

    /**
     * 入队，队列满时返回 false 并打印告警
     * 未启动时数据会积压在队列中，start() 后会统一消费
     */
    public boolean offer(T item) {
        boolean success = queue.offer(item);
        if (!success) {
            log.warn("[{}] 队列已满，数据被丢弃! size={}/{}", name, queue.size(), queue.size() + 1);
        }
        return success;
    }

    /**
     * 循环 drainTo 直到队列为空，处理积压场景
     */
    private void flush() {
        if (shutdown.get()) {
            return;
        }
        try {
            while (!queue.isEmpty()) {
                List<T> batch = new ArrayList<>(batchSize);
                queue.drainTo(batch, batchSize);
                if (batch.isEmpty()) {
                    break;
                }
                try {
                    sink.accept(batch);
                } catch (Exception e) {
                    log.error("[{}] 批量消费异常，本批 {} 条数据丢失", name, batch.size(), e);
                }
            }
        } catch (Exception e) {
            log.error("[{}] flush 循环异常", name, e);
        }
    }

    /**
     * 优雅关闭：flush 剩余数据 + 停止调度器
     * 配合 Spring @PreDestroy 或手动调用
     */
    @PreDestroy
    public void shutdown() {
        if (!shutdown.compareAndSet(false, true)) {
            return;
        }
        log.info("[{}] GenericBatcher 正在关闭，剩余队列: {} 条", name, queue.size());
        if (scheduler != null) {
            scheduler.shutdown();
        }
        // 最终 flush 残留数据
        flush();
        if (scheduler != null) {
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        log.info("[{}] GenericBatcher 已关闭", name);
    }

    /**
     * 当前队列积压数量，可用于监控
     */
    public int pendingSize() {
        return queue.size();
    }
}
