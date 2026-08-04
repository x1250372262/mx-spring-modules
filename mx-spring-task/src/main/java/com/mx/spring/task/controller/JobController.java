package com.mx.spring.task.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.task.core.JobVO;
import com.mx.spring.task.core.TaskManager;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 任务管理 REST 接口
 *
 * @author mengxiang
 */
@MxRestController
@RequestMapping("/mx/task")
@RequiredArgsConstructor
public class JobController {

    private final TaskManager taskManager;

    // ======================== 查询 ========================

    /**
     * 获取所有任务列表
     */
    @GetMapping("/list")
    public MxResult list() {
        List<JobVO> taskList =  taskManager.getJobList().stream()
                .map(JobVO::from)
                .collect(Collectors.toList());
        return MxResult.okData(taskList);
    }

    /**
     * 获取单个任务详情
     */
    @GetMapping("/detail/{name}")
    public MxResult get(@PathVariable String name) {
        return MxResult.okData(JobVO.from(taskManager.getJob(name)));
    }

    // ======================== 操作 ========================

    /**
     * 启动任务
     */
    @PostMapping("/start")
    public MxResult start(@NotBlank(message = "任务名称不能为空") @RequestParam String name) {
        taskManager.start(name);
        return MxResult.ok();
    }

    /**
     * 停止任务
     */
    @PostMapping("/stop")
    public MxResult stop(@NotBlank(message = "任务名称不能为空") @RequestParam String name) {
        taskManager.stop(name);
        return MxResult.ok();
    }

    /**
     * 立即执行一次
     */
    @PostMapping("/execute")
    public MxResult executeOnce(@NotBlank(message = "任务名称不能为空") @RequestParam String name) {
        taskManager.execute(name);
        return MxResult.ok();
    }

    /**
     * 修改 cron 表达式
     */
    @PutMapping("/update/cron")
    public MxResult updateCron(@NotBlank(message = "任务名称不能为空") @RequestParam String name,
                               @NotBlank(message = "表达式不能为空") @RequestParam String cron) {
        taskManager.updateCron(name, cron);
        return MxResult.ok();
    }

    /**
     * 停止所有任务
     */
    @PostMapping("/stop/all")
    public MxResult stopAll() {
        taskManager.stopAll();
        return MxResult.ok();
    }

    /**
     * 移除任务（一次性任务执行完毕或业务取消）
     */
    @PostMapping("/remove")
    public MxResult remove(@NotBlank(message = "任务名称不能为空") @RequestParam String name) {
        taskManager.remove(name);
        return MxResult.ok();
    }

}
