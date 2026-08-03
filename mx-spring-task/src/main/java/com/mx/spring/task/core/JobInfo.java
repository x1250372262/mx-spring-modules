package com.mx.spring.task.core;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 任务信息
 *
 * @author mengxiang
 */
@Data
@Builder
public class JobInfo {

    /** 任务名称 */
    private String name;

    /** 业务 ID（动态任务使用），执行时可通过 JobContext.jobId 获取 */
    private String jobId;

    /** cron 表达式 */
    private String cron;

    /** 是否自动启动 */
    private boolean autoStart;

    /** 首次执行延迟（秒） */
    private long initialDelay;

    /** 任务描述 */
    private String description;

    /** 任务实例 */
    private IMxJob job;

    /** 是否一次性任务：执行完后自动移除 */
    @Builder.Default
    private boolean oneShot = false;

    /** 扩展参数，执行时可通过 JobContext.data 获取 */
    private Map<String, Object> data;

    /** 运行状态 */
    @Builder.Default
    private volatile JobStatus status = JobStatus.STOPPED;

    public enum JobStatus {
        RUNNING,
        WAITING,
        STOPPED
    }

}
