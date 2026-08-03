package com.mx.spring.task.core;

import cn.hutool.extra.spring.SpringUtil;
import com.mx.spring.dev.exception.MxExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronExpression;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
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
        jobs.put(name, jobInfo);
        log.info("注册任务:{}", name);
        // 没有 cron 的任务先注册但不启动，等待动态配置 cron 后再启动
        if (jobInfo.isAutoStart()) {
            start(name);
        }
    }

    // ======================== 动态任务注册（便捷方法） ========================

    /**
     * 注册并启动一个动态任务
     *
     * @param name  任务唯一名称，如 reminder_123
     * @param jobId 业务 ID，执行时通过 {@link JobContext#getJobId()} 获取
     * @param cron  cron 表达式
     * @param job   任务执行逻辑
     * @return 注册后的任务信息
     */
    public JobInfo register(String name, String jobId, String cron, IMxJob job) {
        return register(name, jobId, cron, false, job, null);
    }

    /**
     * 注册并启动一个动态任务
     *
     * @param name    任务唯一名称
     * @param jobId   业务 ID，执行时通过 {@link JobContext#getJobId()} 获取
     * @param cron    cron 表达式
     * @param oneShot 是否一次性任务，执行完自动移除
     * @param job     任务执行逻辑
     * @return 注册后的任务信息
     */
    public JobInfo register(String name, String jobId, String cron, boolean oneShot, IMxJob job) {
        return register(name, jobId, cron, oneShot, job, null);
    }

    /**
     * 注册并启动一个动态任务
     *
     * @param name    任务唯一名称
     * @param jobId   业务 ID，执行时通过 {@link JobContext#getJobId()} 获取
     * @param cron    cron 表达式
     * @param oneShot 是否一次性任务，执行完自动移除
     * @param job     任务执行逻辑
     * @param data    扩展参数，执行时通过 {@link JobContext#getData()} 获取
     * @return 注册后的任务信息
     */
    public JobInfo register(String name, String jobId, String cron, boolean oneShot, IMxJob job, Map<String, Object> data) {
        JobInfo jobInfo = JobInfo.builder()
                .name(name)
                .jobId(jobId)
                .cron(cron)
                .autoStart(true)
                .oneShot(oneShot)
                .job(job)
                .data(data)
                .build();
        register(jobInfo);
        return jobInfo;
    }

    /**
     * 注册并启动一个动态任务（任务为 Spring 托管的 Bean）
     *
     * @param name     任务唯一名称
     * @param jobId    业务 ID，执行时通过 {@link JobContext#getJobId()} 获取
     * @param cron     cron 表达式
     * @param jobClass 任务执行类（必须是 Spring Bean），内部通过 {@link SpringUtil#getBean(Class)} 获取实例
     * @return 注册后的任务信息
     */
    public JobInfo register(String name, String jobId, String cron, Class<? extends IMxJob> jobClass) {
        return register(name, jobId, cron, false, jobClass, null);
    }

    /**
     * 注册并启动一个动态任务（任务为 Spring 托管的 Bean）
     *
     * @param name     任务唯一名称
     * @param jobId    业务 ID，执行时通过 {@link JobContext#getJobId()} 获取
     * @param cron     cron 表达式
     * @param oneShot  是否一次性任务，执行完自动移除
     * @param jobClass 任务执行类（必须是 Spring Bean），内部通过 {@link SpringUtil#getBean(Class)} 获取实例
     * @return 注册后的任务信息
     */
    public JobInfo register(String name, String jobId, String cron, boolean oneShot, Class<? extends IMxJob> jobClass) {
        return register(name, jobId, cron, oneShot, jobClass, null);
    }

    /**
     * 注册并启动一个动态任务（任务为 Spring 托管的 Bean）
     *
     * @param name    任务唯一名称
     * @param jobId   业务 ID，执行时通过 {@link JobContext#getJobId()} 获取
     * @param cron    cron 表达式
     * @param oneShot 是否一次性任务，执行完自动移除
     * @param jobClass     任务执行类（必须是 Spring Bean），内部通过 {@link SpringUtil#getBean(Class)} 获取实例
     * @param data    扩展参数，执行时通过 {@link JobContext#getData()} 获取
     * @return 注册后的任务信息
     */
    public JobInfo register(String name, String jobId, String cron, boolean oneShot, Class<? extends IMxJob> jobClass, Map<String, Object> data) {
        JobInfo jobInfo = JobInfo.builder()
                .name(name)
                .jobId(jobId)
                .cron(cron)
                .autoStart(true)
                .oneShot(oneShot)
                .job(SpringUtil.getBean(jobClass))
                .data(data)
                .build();
        register(jobInfo);
        return jobInfo;
    }



    // ======================== 启动 / 停止 ========================

    public void start(String name) {
        JobInfo jobInfo = getJob(name);
        if (StringUtils.isBlank(jobInfo.getCron())) {
            log.warn("任务 {} 未配置 cron 表达式，无法启动，请先通过接口设置 cron", name);
            return;
        }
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
        logNextExecution(name, jobInfo);
    }

    /**
     * 打印下次执行时间，便于确认任务何时会真正触发
     */
    private void logNextExecution(String name, JobInfo jobInfo) {
        try {
            ZonedDateTime next = CronExpression.parse(jobInfo.getCron()).next(ZonedDateTime.now());
            log.info("启动任务:{} cron:{} 下次执行:{}", name, jobInfo.getCron(), next);
        } catch (Exception e) {
            log.info("启动任务:{} cron:{}", name, jobInfo.getCron());
        }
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

    /**
     * 移除任务：停止调度并从任务列表中删除（用于一次性任务执行完毕或业务取消）
     */
    public void remove(String name) {
        stop(name);
        jobs.remove(name);
        log.info("移除任务:{}", name);
    }

    // ======================== 执行 ========================

    public void execute(String name) {
        JobInfo jobInfo = getJob(name);
        try {
            log.info("执行任务:{}", name);
            JobContext context = JobContext.builder()
                    .jobName(jobInfo.getName())
                    .jobId(jobInfo.getJobId())
                    .cron(jobInfo.getCron())
                    .description(jobInfo.getDescription())
                    .data(jobInfo.getData())
                    .build();
            jobInfo.getJob().execute(context);
            log.info("任务执行成功:{}", name);
        } catch (Exception e) {
            log.error("任务执行异常:{}", name, e);
        } finally {
            // 一次性任务执行完后自动移除
            if (jobInfo.isOneShot()) {
                remove(name);
            }
        }
    }

    // ======================== 修改 Cron ========================

    /**
     * 修改 cron：先更新内存调度，再通知 provider 持久化
     */
    public synchronized void updateCron(String name, String cron) {
        JobInfo jobInfo = getJob(name);
        if (StringUtils.isBlank(cron)) {
            throw new IllegalArgumentException("任务 cron 不能为空:" + name);
        }
        boolean running = isRunning(name);
        // 1. 先更新内存
        stop(name);
        jobInfo.setCron(cron);
        // 运行中 或 配置了自动启动（含原先无 cron 现在刚补上）→ 启动
        if (running || jobInfo.isAutoStart()) {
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
