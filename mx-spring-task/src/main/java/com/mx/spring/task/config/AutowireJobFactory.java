package com.mx.spring.task.config;

import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;
import org.quartz.spi.TriggerFiredBundle;

/**
 * 扩展 {@link SpringBeanJobFactory}，创建 Quartz Job 实例后自动注入 Spring 依赖，
 * 使 {@code implements org.quartz.Job} 的类可以直接使用 {@code @Autowired} 注入。
 *
 * @author mengxiang
 */
public class AutowireJobFactory extends SpringBeanJobFactory {

    private final AutowireCapableBeanFactory beanFactory;

    AutowireJobFactory(AutowireCapableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @SuppressWarnings("NullableProblems")
    @Override
    protected Object createJobInstance(TriggerFiredBundle bundle) throws Exception {
        Object job = super.createJobInstance(bundle);
        beanFactory.autowireBean(job);
        return job;
    }
}
