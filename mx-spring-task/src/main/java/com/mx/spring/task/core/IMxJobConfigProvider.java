package com.mx.spring.task.core;

import com.mx.spring.task.config.TaskConfig;
import org.springframework.lang.Nullable;

/**
 * 任务配置提供者
 * <p>
 * 默认使用 {@link com.mx.spring.task.config.DefaultMxJobConfigProvider}（从 YAML 读取）。
 * 实现此接口并注册为 Spring bean 即可替换为自定义配置源（数据库、JSON、配置中心等）。
 * <p>
 * 查找链：自定义 provider → YAML → @MxJob 注解
 * <p>
 * 自定义 provider 对不认识的 job 返回 null 即可，框架会自动 fallback 到 YAML。
 *
 * @author mengxiang
 */
public interface IMxJobConfigProvider {

    /**
     * 获取任务 cron 表达式
     */
    String getCron(String jobName);

    /**
     * 获取任务是否自动启动
     *
     * @return null = 未配置，走注解兜底
     */
    default Boolean isAutoStart(String jobName) {
        return null;
    }

    /**
     * 保存任务配置
     * @param jobName
     * @param cron
     */
    default void updateCron(String jobName, String cron) {
        // 默认不持久化
    }

}
