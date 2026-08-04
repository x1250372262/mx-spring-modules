package com.mx.spring.task.core;

import cn.hutool.extra.spring.SpringUtil;
import com.mx.spring.dev.exception.MxExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.beans.factory.DisposableBean;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.mx.spring.task.code.TaskCode.TASK_NOT_EXIT;

/**
 * 任务管理器
 * <p>
 * 底层调度引擎使用 Quartz（支持 7 字段 cron 含年份），对外 API 与前端接口保持不变。
 * 每个任务对应一个 Quartz {@link JobDetail} + {@link CronTrigger}，触发后由 {@link MxQuartzJob}
 * 转接到 {@link #execute(String)} 执行。
 *
 * @author mengxiang
 */
@Slf4j
public class TaskManager implements DisposableBean {

    private final Scheduler scheduler;
    private final IMxJobConfigProvider configProvider;

    private final Map<String, JobInfo> jobs = new ConcurrentHashMap<>();
    private final Map<String, TriggerKey> triggerKeys = new ConcurrentHashMap<>();

    public TaskManager(Scheduler scheduler,
                       IMxJobConfigProvider configProvider) {
        this.scheduler = scheduler;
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
     * @param name     任务唯一名称
     * @param jobId    业务 ID，执行时通过 {@link JobContext#getJobId()} 获取
     * @param cron     cron 表达式
     * @param oneShot  是否一次性任务，执行完自动移除
     * @param jobClass 任务执行类（必须是 Spring Bean），内部通过 {@link SpringUtil#getBean(Class)} 获取实例
     * @param data     扩展参数，执行时通过 {@link JobContext#getData()} 获取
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

    /**
     * 将指定时间转换为一次性执行的 cron 表达式（含年份）
     * <p>
     * 如 2027-08-05 14:00:00 → {@code 0 0 14 5 8 ? 2027}（仅在 2027 年 8 月 5 日 14:00:00 触发一次）
     *
     * @param date 触发时间
     * @return Quartz cron 表达式（7 字段，含年份）
     */
    public static String toOneShotCron(Date date) {
        return cn.hutool.core.date.DateUtil.format(date, "ss mm HH dd MM ? yyyy");
    }

    // ======================== 启动 / 停止 ========================

    public void start(String name) {
        JobInfo jobInfo = getJob(name);
        if (StringUtils.isBlank(jobInfo.getCron())) {
            log.warn("任务 {} 未配置 cron 表达式，无法启动，请先通过接口设置 cron", name);
            return;
        }
        if (triggerKeys.containsKey(name)) {
            log.warn("任务已经在运行中:{}", name);
            return;
        }
        try {
            JobKey jobKey = JobKey.jobKey(name);
            if (scheduler.checkExists(jobKey)) {
                scheduler.deleteJob(jobKey);
            }
            JobDetail jobDetail = JobBuilder.newJob(MxQuartzJob.class)
                    .withIdentity(jobKey)
                    .usingJobData(MxQuartzJob.TASK_NAME_KEY, name)
                    .build();
            CronTrigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(TriggerKey.triggerKey(name))
                    .withSchedule(CronScheduleBuilder.cronSchedule(jobInfo.getCron()))
                    .build();
            long delay = jobInfo.getInitialDelay();
            if (delay > 0) {
                trigger = trigger.getTriggerBuilder()
                        .startAt(Date.from(Instant.now().plusSeconds(delay)))
                        .build();
                jobInfo.setStatus(JobInfo.JobStatus.WAITING);
            } else {
                jobInfo.setStatus(JobInfo.JobStatus.RUNNING);
            }
            scheduler.scheduleJob(jobDetail, trigger);
            triggerKeys.put(name, trigger.getKey());
            logNextExecution(name, jobInfo);
        } catch (Exception e) {
            log.error("启动任务失败:{}", name, e);
        }
    }

    /**
     * 打印下次执行时间，便于确认任务何时会真正触发
     */
    private void logNextExecution(String name, JobInfo jobInfo) {
        try {
            org.quartz.CronExpression cronExpression = new org.quartz.CronExpression(jobInfo.getCron());
            Date next = cronExpression.getNextValidTimeAfter(new Date());
            log.info("启动任务:{} cron:{} 下次执行:{}", name, jobInfo.getCron(), next);
        } catch (Exception e) {
            log.info("启动任务:{} cron:{}", name, jobInfo.getCron());
        }
    }

    public void stop(String name) {
        TriggerKey triggerKey = triggerKeys.remove(name);
        if (triggerKey == null) {
            return;
        }
        try {
            scheduler.unscheduleJob(triggerKey);
            scheduler.deleteJob(JobKey.jobKey(name));
        } catch (SchedulerException e) {
            log.error("停止任务失败:{}", name, e);
        }
        getJob(name).setStatus(JobInfo.JobStatus.STOPPED);
        log.info("停止任务:{}", name);
    }

    public void stopAll() {
        new ArrayList<>(triggerKeys.keySet()).forEach(this::stop);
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
        if (jobInfo.getStatus() == JobInfo.JobStatus.WAITING) {
            jobInfo.setStatus(JobInfo.JobStatus.RUNNING);
        }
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
        return triggerKeys.containsKey(name);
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
