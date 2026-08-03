package com.mx.spring.task.core;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 任务执行上下文
 * <p>
 * 由 {@link TaskManager} 在执行任务时注入，任务实现可通过它获取自身信息（任务名称、业务 ID 等）。
 *
 * @author mengxiang
 */
@Data
@Builder
public class JobContext {

    /**
     * 任务唯一名称，如 reminder_123
     */
    private String jobName;

    /**
     * 业务 ID，动态任务注册时携带，如提醒记录 id
     */
    private String jobId;

    /**
     * 当前 cron 表达式
     */
    private String cron;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 扩展参数，注册任务时传入的任意业务数据
     */
    private Map<String, Object> data;
}
