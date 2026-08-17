package com.ceshi.app.queue;

import com.mx.spring.jdbc.queue.IQueueConsume;
import com.mx.spring.jdbc.queue.QueueMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/17.
 * @Time: 11:44.
 * @Description:
 */
@Component
@Slf4j
public class TestQueueConsume  implements IQueueConsume {

    @Override
    public void consume(List<QueueMessage<?>> consumeList) {
        log.warn("[DefaultQueueConsume] 队列消费未配置，{} 条消息被丢弃", consumeList.size());
    }
}
