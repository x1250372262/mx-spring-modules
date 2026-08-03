package com.mx.spring.task.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * 任务配置
 *
 * @author mengxiang
 */
@Data
@ConfigurationProperties(prefix = "mx.task")
public class TaskConfig {

    /**
     * 是否启用任务模块
     */
    private boolean enabled = true;

    /**
     * 调度线程池大小
     */
    private int poolSize = 4;

    /**
     * 任务配置，key 为任务名称
     * <p>
     * 配置文件中的值会覆盖 @MxJob 注解中的值
     */
    private Map<String, JobConfig> jobs = new HashMap<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JobConfig {

        /**
         * cron表达式，覆盖注解中的 cron
         */
        private String cron = "";

        /**
         * 是否自动启动，覆盖注解中的 autoStart
         */
        private Boolean autoStart = true;

    }

}
