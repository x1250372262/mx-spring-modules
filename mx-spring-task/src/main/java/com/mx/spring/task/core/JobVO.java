package com.mx.spring.task.core;

import lombok.Builder;
import lombok.Data;

/**
 * 任务视图对象（不暴露内部 IMxJob 实例）
 *
 * @author mengxiang
 */
@Data
@Builder
public class JobVO {

    private String name;
    private String jobId;
    private String cron;
    private Boolean autoStart;
    private Long initialDelay;
    private String description;
    private Boolean oneShot;
    private String status;

    public static JobVO from(JobInfo info) {
        return JobVO.builder()
                .name(info.getName())
                .jobId(info.getJobId())
                .cron(info.getCron())
                .autoStart(info.isAutoStart())
                .initialDelay(info.getInitialDelay())
                .description(info.getDescription())
                .oneShot(info.isOneShot())
                .status(info.getStatus().name())
                .build();
    }

}
