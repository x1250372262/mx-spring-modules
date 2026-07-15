package com.mx.spring.task.core;

import com.mx.spring.dev.exception.MxExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import static com.mx.spring.task.code.TaskCode.TASK_NOT_EXIT;

/**
 * 任务管理器
 * <p>
 * 封装 Spring 原生的 {@link ScheduledTaskRegistrar} + {@link CronTask} + {@link ScheduledTask}，
 * 提供运行时的启停、修改 cron、立即执行、执行日志等功能。
 *
 * @author mengxiang
 */
@Slf4j
public class TaskManager implements DisposableBean {

    private final ScheduledTaskRegistrar registrar;
    private final TaskScheduler taskScheduler;
    private final IMxJobConfigProvider configProvider;

    private final Map<String, JobInfo> jobs = new ConcurrentHashMap<>();
    private final Map<String, ScheduledTask> scheduledTasks = new ConcurrentHashMap<>();
    private final Map<String, ScheduledFuture<?>> delayFutures = new ConcurrentHashMap<>();

    public TaskManager(TaskScheduler taskScheduler,
                       IMxJobConfigProvider configProvider) {
        this.taskScheduler = taskScheduler;
        this.registrar = new ScheduledTaskRegistrar();
        this.registrar.setTaskScheduler(taskScheduler);
        this.configProvider = configProvider;
    }

    // ======================== 注册 ========================

    public void register(JobInfo jobInfo) {
        String name = jobInfo.getName();
        if (jobs.containsKey(name)) {
            throw new IllegalArgumentException("任务已存在:" + name);
        }
        if (jobInfo.getCron() == null || jobInfo.getCron().isBlank()) {
            throw new IllegalArgumentException("任务 cron 不能为空:" + name);
        }
        jobs.put(name, jobInfo);
        log.info("注册任务:{}", name);
        if (jobInfo.isAutoStart()) {
            start(name);
        }
    }

    // ======================== 启动 / 停止 ========================

    public void start(String name) {
        JobInfo jobInfo = getJob(name);
        if (scheduledTasks.containsKey(name) || delayFutures.containsKey(name)) {
            log.warn("任务已经在运行中:{}", name);
            return;
        }
        long delay = jobInfo.getInitialDelay();
        if (delay > 0) {
            jobInfo.setStatus(JobInfo.JobStatus.WAITING);
            ScheduledFuture<?> delayFuture = taskScheduler.schedule(
                    () -> doSchedule(name),
                    Instant.now().plusSeconds(delay)
            );
            delayFutures.put(name, delayFuture);
            log.info("任务将在 {} 秒后首次执行:{}", delay, name);
        } else {
            doSchedule(name);
        }
    }

    private void doSchedule(String name) {
        JobInfo jobInfo = getJob(name);
        delayFutures.remove(name);
        CronTask cronTask = new CronTask(() -> execute(name), jobInfo.getCron());
        ScheduledTask scheduledTask = registrar.scheduleCronTask(cronTask);
        scheduledTasks.put(name, scheduledTask);
        jobInfo.setStatus(JobInfo.JobStatus.RUNNING);
        log.info("启动任务:{} cron:{}", name, jobInfo.getCron());
    }

    public void stop(String name) {
        ScheduledFuture<?> delayFuture = delayFutures.remove(name);
        if (delayFuture != null) {
            delayFuture.cancel(false);
        }
        ScheduledTask scheduledTask = scheduledTasks.remove(name);
        if (scheduledTask != null) {
            scheduledTask.cancel();
        }
        if (delayFuture != null || scheduledTask != null) {
            getJob(name).setStatus(JobInfo.JobStatus.STOPPED);
            log.info("停止任务:{}", name);
        }
    }

    public void stopAll() {
        List<String> names = new ArrayList<>(scheduledTasks.keySet());
        names.addAll(delayFutures.keySet());
        names.forEach(this::stop);
    }

    // ======================== 执行 ========================

    public void execute(String name) {
        try {
            log.info("执行任务:{}", name);
            getJob(name).getJob().execute();
            log.info("任务执行成功:{}", name);
        } catch (Exception e) {
            log.error("任务执行异常:{}", name, e);
        }
    }

    // ======================== 修改 Cron ========================

    /**
     * 修改 cron：先更新内存调度，再通知 provider 持久化
     */
    public synchronized void updateCron(String name, String cron) {
        JobInfo jobInfo = getJob(name);
        boolean running = isRunning(name);
        // 1. 先更新内存
        stop(name);
        jobInfo.setCron(cron);
        if (running) {
            start(name);
        }
        // 2. 再持久化到 provider
        try {
            configProvider.updateCron(name, cron);
        } catch (Exception e) {
            log.error("provider 保存 cron 失败:{}", name, e);
        }
    }

    // ======================== 查询 ========================

    public JobInfo getJob(String name) {
        JobInfo jobInfo = jobs.get(name);
        if (jobInfo == null) {
            throw MxExceptionUtil.create(TASK_NOT_EXIT);
        }
        return jobInfo;
    }


    public Map<String, JobInfo> getJobMap() {
        return jobs;
    }

    public List<JobInfo> getJobList() {
        return new ArrayList<>(jobs.values());
    }

    public boolean isRunning(String name) {
        return scheduledTasks.containsKey(name) || delayFutures.containsKey(name);
    }

    public JobInfo.JobStatus getStatus(String name) {
        return getJob(name).getStatus();
    }

    // ======================== 关闭 ========================

    @Override
    public void destroy() {
        log.info("关闭所有调度任务...");
        stopAll();
        jobs.clear();
    }

}
