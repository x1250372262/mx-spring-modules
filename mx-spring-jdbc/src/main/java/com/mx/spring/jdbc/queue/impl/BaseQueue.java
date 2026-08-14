package com.mx.spring.jdbc.queue.impl;

import com.mx.spring.jdbc.queue.IQueueConsume;
import com.mx.spring.jdbc.queue.QueueMessage;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 通用异步批量队列。
 * <p>
 * 设计目标：
 * <ul>
 *     <li>解耦异步调用：生产者 {@link #offer(QueueMessage)} 入队后立即返回，真正落库/发送由后台线程串行完成；</li>
 *     <li>控制资源占用：每个实例只维护一个消费线程，同一时刻最多一条数据在处理中，
 *         避免并发写库把数据库连接池打满；</li>
 *     <li>攒批消费：每次最多取 {@code batchSize} 条交给业务处理，{@code batchSize=1} 即逐条；</li>
 *     <li>低 CPU 占用：队列为空时消费线程阻塞等待（{@link BlockingQueue#take()}），不空转；</li>
 *     <li>优雅停机：停机时先把队列残留数据刷完，不丢数据。</li>
 * </ul>
 * <p>
 * 使用方式：构造后调用 {@link #configure(int, int)} 设置参数，再调用 {@link #start()} 启动。
 * 通常由 {@code QueueManager} 管理，业务方不直接操作本类。
 *
 * @Author: xujianpeng.
 * @Date 2026/8/13.
 * @Description: 通用异步批量队列
 */
@Slf4j
public class BaseQueue {

    private final String name;

    private final IQueueConsume iQueueConsume;

    /**
     * 元素队列。用 {@link BlockingQueue} 实现阻塞等待，队列空时消费线程挂起、不占用 CPU。
     * 在 {@link #start()} 时根据 queueCapacity 创建。
     */
    private BlockingQueue<QueueMessage<?>> queue;

    /**
     * 每批消费条数。1 表示逐条消费（适合 MySQL 等对连接敏感的落库），大于 1 表示攒批（适合 ClickHouse 批量写入）。
     */
    private int batchSize = 1;

    /**
     * 队列容量。
     */
    private int queueCapacity = 10_000;

    /**
     * 运行标记。volatile 保证停机线程（stop）修改后，消费线程能立刻可见。
     */
    private volatile boolean running = false;

    /**
     * 单线程执行器，承载唯一的长生命周期消费循环。
     */
    private ThreadPoolTaskExecutor executor;

    /**
     * 消费线程引用。执行器不暴露内部线程，这里在 run() 里捕获，供停机时 interrupt 唤醒阻塞中的 take()。
     */
    private volatile Thread workerThread;

    /**
     * 构造队列。
     *
     * @param name       队列名称，用于消费线程命名与日志定位
     * @param iQueueConsume 消费实现
     */
    public BaseQueue(String name, IQueueConsume iQueueConsume) {
        this.name = name;
        this.iQueueConsume = iQueueConsume;
    }

    /**
     * 配置队列参数，必须在 {@link #start()} 之前调用。
     *
     * @param batchSize 每批消费条数，必须大于 0
     * @param capacity  队列容量，必须大于 0
     * @return this，支持链式调用
     */
    public BaseQueue configure(int batchSize, int capacity) {
        if (running) {
            throw new IllegalStateException("[" + name + "] 队列已启动，无法配置");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("batchSize 必须大于 0");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity 必须大于 0");
        }
        this.batchSize = batchSize;
        this.queueCapacity = capacity;
        return this;
    }

    /**
     * 入队（非阻塞）。
     * <p>
     * 队列满时立即返回 false 并丢弃该元素，不会阻塞生产者线程；调用方可根据返回值做降级处理。
     *
     * @param item 待入队元素，为 null 时直接返回 false
     * @return true 表示入队成功，false 表示队列已满被丢弃
     */
    public boolean offer(QueueMessage<?> item) {
        if (item == null) {
            return false;
        }
        if (!running) {
            log.warn("[{}] 队列未启动，丢弃元素: {}", name, item);
            return false;
        }
        boolean success = queue.offer(item);
        if (!success) {
            log.warn("[{}] 队列已满，丢弃元素: {}", name, item);
        }
        return success;
    }

    /**
     * 启动消费线程（幂等）。
     * <p>
     * 启动前必须先调用 {@link #configure(int, int)} 设置参数（或使用默认值）。
     */
    public synchronized void start() {
        if (running) {
            return;
        }
        this.queue = new LinkedBlockingQueue<>(queueCapacity);
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        // 核心=最大=1，固定单消费线程
        taskExecutor.setCorePoolSize(1);
        taskExecutor.setMaxPoolSize(1);
        taskExecutor.setThreadNamePrefix(name + "-worker-");
        // daemon 线程，避免阻塞 JVM 退出
        taskExecutor.setDaemon(true);
        // 停机时等待任务结束（配合 stop 里的 shutdown，最多等 5 秒）
        taskExecutor.setWaitForTasksToCompleteOnShutdown(true);
        taskExecutor.setAwaitTerminationSeconds(5);
        taskExecutor.initialize();
        this.executor = taskExecutor;
        this.workerThread = null;
        running = true;
        executor.execute(this::run);
        log.info("[{}] 队列消费线程已启动, batchSize={}, capacity={}", name, batchSize, queueCapacity);
    }

    /**
     * 停止消费线程（幂等）。
     * <p>
     * 先设置停机标记并中断消费线程唤醒它退出循环，再关闭执行器等待线程结束，
     * 最后把队列中残留元素同步刷完，避免停机丢数据。
     */
    @PreDestroy
    public synchronized void stop() {
        if (!running) {
            return;
        }
        running = false;
        if (workerThread != null) {
            // 唤醒阻塞中的 take()，让消费线程尽快退出循环
            workerThread.interrupt();
        }
        if (executor != null) {
            // waitForTasksToCompleteOnShutdown=true 时会等待正在执行的任务结束（最多 5 秒）
            executor.shutdown();
        }
        // 兜底：消费线程退出后仍残留的数据，由停机线程同步刷完
        drainRemaining();
        log.info("[{}] 队列消费线程已停止", name);
    }

    /**
     * 消费线程主循环。
     * <p>
     * 流程：阻塞取第一条 → 继续攒批凑满 batchSize 或取空为止 → 交给业务消费。
     * 队列为空时线程挂在 take() 上等待，不空转、不占 CPU；
     * 停机时 stop() 会设置 running=false 并中断，这里捕获中断后退出循环，剩余数据交给 stop() 刷空。
     */
    private void run() {
        // 捕获执行器分配的实际线程，供停机时 interrupt
        workerThread = Thread.currentThread();
        while (running) {
            QueueMessage<?> first;
            try {
                // 阻塞等待第一条元素：队列为空时线程挂起，不占用 CPU
                first = queue.take();
            } catch (InterruptedException e) {
                // 停机信号：恢复中断标记并退出循环，残留数据由 stop() 统一刷空
                Thread.currentThread().interrupt();
                break;
            }
            List<QueueMessage<?>> batch = new ArrayList<>(batchSize);
            batch.add(first);
            // 继续攒批：把队列里能立刻拿到的元素一次取走，凑满 batchSize 或取空为止
            queue.drainTo(batch, batchSize - 1);
            consumeSafely(batch);
        }
    }

    /**
     * 停机时同步刷空队列残留数据，保证优雅停机不丢数据。
     * <p>
     * 只在 stop() 中调用一次；drainTo 为非阻塞操作，队列取空后自然结束。
     */
    private void drainRemaining() {
        while (!queue.isEmpty()) {
            List<QueueMessage<?>> batch = new ArrayList<>(batchSize);
            queue.drainTo(batch, batchSize);
            if (batch.isEmpty()) {
                break;
            }
            consumeSafely(batch);
        }
    }

    /**
     * 安全消费：捕获业务异常只记日志，保证消费线程不被单条坏数据打断。
     */
    private void consumeSafely(List<QueueMessage<?>> batch) {
        try {
            iQueueConsume.consume(batch);
        } catch (Exception e) {
            log.error("[{}] 队列消费异常，已跳过本批数据", name, e);
        }
    }
}
