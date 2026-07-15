package com.mx.spring.task.core;

import lombok.Builder;
import lombok.Data;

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

    /** 运行状态 */
    @Builder.Default
    private volatile JobStatus status = JobStatus.STOPPED;

    public enum JobStatus {
        RUNNING,
        WAITING,
        STOPPED
    }

}
