package com.mx.spring.jdbc.queue;

/**
 * 存储类型：队列路由的维度。
 * <p>
 * {@code queueManager.push(StoreType.MYSQL, message)} → MySQL 队列；
 * {@code queueManager.push(StoreType.CLICKHOUSE, message)} → ClickHouse 队列。
 * <p>
 * 注意：不要与 MyBatis-Plus 的 {@code com.baomidou.mybatisplus.annotation.DbType} 混淆。
 *
 * @Author: xujianpeng.
 * @Date 2026/8/13.
 * @Description: 存储类型枚举
 */
public enum StoreType {

    /**
     * MySQL：建议 batchSize=1，逐条消费
     */
    MYSQL,

    /**
     * ClickHouse：建议 batchSize 调大（如 200），攒批写入
     */
    CLICKHOUSE
}
