package com.ceshi.app.task;

import com.mx.spring.task.annotation.MxJob;
import com.mx.spring.task.core.IMxJob;
import com.mx.spring.task.core.JobContext;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/14.
 * @Time: 12:27.
 * @Description:
 */
@Slf4j
@MxJob(name = "demoTask1", cron = "*/10 * * * * ?",description = "测试任务",initialDelay = 5)
public class Demo1Task implements IMxJob {
    @Override
    public void execute(JobContext context) throws Exception {
        log.info("定时任务1 jobName:{} jobId:{}", context.getJobName(), context.getJobId());
    }
}
