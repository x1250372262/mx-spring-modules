package com.mx.spring.task.config;

import com.mx.spring.task.controller.JobController;
import com.mx.spring.task.core.IMxJobConfigProvider;
import com.mx.spring.task.core.TaskManager;
import com.mx.spring.task.core.TaskScanner;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * 任务自动配置
 *
 * @author mengxiang
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "mx.task", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(TaskConfig.class)
@RequiredArgsConstructor
public class MxTaskAutoConfiguration {

    private final TaskConfig taskConfig;

    /**
     * 默认配置提供者（从 YAML 读取）。
     * 用户实现 IMxJobConfigProvider 并注册为 bean 后，此默认实现自动失效。
     */
    @Bean
    @ConditionalOnMissingBean
    public IMxJobConfigProvider defaultMxJobConfigProvider() {
        return new DefaultMxJobConfigProvider(taskConfig);
    }

    @Bean
    @ConditionalOnMissingBean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(taskConfig.getPoolSize());
        scheduler.setThreadNamePrefix("mx-task-");
        scheduler.initialize();
        return scheduler;
    }

    @Bean
    @ConditionalOnMissingBean
    public TaskManager taskManager(TaskScheduler taskScheduler,
                                   IMxJobConfigProvider configProvider) {
        return new TaskManager(taskScheduler, configProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public TaskScanner taskScanner(ApplicationContext applicationContext,
                                   TaskManager taskManager,
                                   IMxJobConfigProvider configProvider) {
        return new TaskScanner(applicationContext, taskManager, taskConfig, configProvider);
    }

    @Bean
    @ConditionalOnWebApplication
    @ConditionalOnMissingBean
    public JobController jobController(TaskManager taskManager) {
        return new JobController(taskManager);
    }

}
