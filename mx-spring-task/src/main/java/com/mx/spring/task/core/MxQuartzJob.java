package com.mx.spring.task.core;

import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Quartz 桥接任务：把 Quartz 的触发转接到 {@link TaskManager#execute(String)}，
 * 使框架对外 API 保持不变，底层调度引擎替换为 Quartz（支持 7 字段 cron 含年份）。
 * <p>
 * TaskManager 由 {@link com.mx.spring.task.config.AutowireJobFactory} 自动注入。
 *
 * @author mengxiang
 */
@Slf4j
public class MxQuartzJob implements Job {

    public static final String TASK_NAME_KEY = "taskName";

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private TaskManager taskManager;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        String taskName = context.getMergedJobDataMap().getString(TASK_NAME_KEY);
        if (taskName == null) {
            log.warn("Quartz 任务缺少 taskName，忽略执行");
            return;
        }
        try {
            taskManager.execute(taskName);
        } catch (Exception e) {
            throw new JobExecutionException("任务执行异常:" + taskName, e);
        }
    }
}
