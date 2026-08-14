package com.mx.spring.jdbc.queue;

import java.util.List;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/13.
 * @Time: 16:33.
 * @Description:
 */
public interface IQueueConsume {

    /**
     * 消费
     * @param consumeList
     */
    void consume(List<QueueMessage<?>> consumeList);
}
