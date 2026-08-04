package com.mx.spring.task.config;

import com.mx.spring.task.core.IMxJobConfigProvider;
import org.springframework.lang.Nullable;

/**
 * 默认配置提供者，从 YAML（mx.task.jobs）读取。
 * <p>
 * 用户实现 IMxJobConfigProvider 并注册为 bean 后，此默认实现自动失效。
 *
 * @author mengxiang
 */
public class DefaultMxJobConfigProvider implements IMxJobConfigProvider {

    private final TaskConfig taskConfig;

    public DefaultMxJobConfigProvider(TaskConfig taskConfig) {
        this.taskConfig = taskConfig;
    }

    @Override
    public String getCron(String jobName) {
        TaskConfig.JobConfig jobConfig = taskConfig.getJobs().get(jobName);
        if(jobConfig == null){
            return null;
        }
        return jobConfig.getCron();
    }

    @Override
    public Boolean isAutoStart(String jobName) {
        TaskConfig.JobConfig jobConfig = taskConfig.getJobs().get(jobName);
        if (jobConfig == null) {
            return null;
        }
        return jobConfig.getAutoStart();
    }
}
