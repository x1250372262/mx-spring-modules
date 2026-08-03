package com.mx.spring.task.core;

import com.mx.spring.task.annotation.MxJob;
import com.mx.spring.task.config.TaskConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;

import java.util.Map;

/**
 * 任务扫描器
 * <p>
 * 启动完成后扫描 @MxJob bean，配置查找链：
 * <pre>
 *   IMxJobConfigProvider（默认 YAML，可替换为数据库等） → @MxJob 注解兜底
 * </pre>
 *
 * @author mengxiang
 */
@Slf4j
public class TaskScanner implements ApplicationListener<ApplicationReadyEvent> {

    private final ApplicationContext applicationContext;
    private final TaskManager taskManager;
    private final TaskConfig taskConfig;
    private final IMxJobConfigProvider configProvider;

    public TaskScanner(ApplicationContext applicationContext,
                       TaskManager taskManager,
                       TaskConfig taskConfig,
                       IMxJobConfigProvider configProvider) {
        this.applicationContext = applicationContext;
        this.taskManager = taskManager;
        this.taskConfig = taskConfig;
        this.configProvider = configProvider;
    }

    @Override
    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
        if (!taskConfig.isEnabled()) {
            log.info("mx-task 已禁用，跳过任务扫描");
            return;
        }

        Map<String, Object> beans = applicationContext.getBeansWithAnnotation(MxJob.class);
        for (Object bean : beans.values()) {
            if (!(bean instanceof IMxJob job)) {
                log.warn("@MxJob 标注的类必须实现 IMxJob:{}", bean.getClass().getName());
                continue;
            }
            MxJob annotation = bean.getClass().getAnnotation(MxJob.class);
            if (annotation == null) {
                continue;
            }
            String name = annotation.name();
            // provider → 注解兜底
            String cron = StringUtils.defaultIfBlank(configProvider.getCron(name), annotation.cron());
            // 即使没有 cron 也注册，方便后续通过接口动态配置 cron 后再启动
            if (StringUtils.isBlank(cron)) {
                log.error("任务 {} 未配置 cron 表达式，跳过注册", name);
                continue;
            }
            taskManager.register(JobInfo.builder()
                    .name(name)
                    .cron(cron)
                    .autoStart(annotation.autoStart())
                    .initialDelay(annotation.initialDelay())
                    .description(annotation.description())
                    .job(job)
                    .build());
        }
    }

}
