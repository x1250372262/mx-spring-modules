package com.ceshi.app.task;

import cn.hutool.core.thread.ThreadUtil;
import com.mx.spring.task.annotation.MxJob;
import com.mx.spring.task.core.IMxJob;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/14.
 * @Time: 12:27.
 * @Description:
 */
@Slf4j
@MxJob(name = "demoTask", cron = "0 20 13 * * ?",description = "测试任务")
public class DemoTask implements IMxJob {
    @Override
    public void execute() throws Exception {
        log.info("定时任务");
    }
}
