package com.mx.spring.jdbc.queue;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 队列消费默认实现（空实现）。
 * <p>
 * 框架提供此默认实现防止启动时报错（Spring 找不到 IQueueConsume Bean）。
 * 业务方如需使用队列，需自定义 IQueueConsume 实现并注册为 Bean，此默认实现将被自动忽略。
 *
 * @Author: xujianpeng.
 * @Date 2026/8/13.
 * @Description: 队列消费默认实现（空实现）
 */
@Slf4j
@Component
@ConditionalOnMissingBean(IQueueConsume.class)
public class DefaultQueueConsume implements IQueueConsume {

    @Override
    public void consume(List<QueueMessage<?>> consumeList) {
        log.warn("[DefaultQueueConsume] 队列消费未配置，{} 条消息被丢弃", consumeList.size());
    }
}
