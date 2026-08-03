package com.mx.spring.task.core;

/**
 * 定时任务接口，所有任务必须实现该接口
 *
 * @author mengxiang
 */
public interface IMxJob {

    /**
     * 执行业务逻辑。
     * <p>
     * 异常由 TaskManager 统一捕获处理，实现类无需自行 try-catch。
     *
     * @param context 任务执行上下文，包含任务名称、业务 ID 等信息
     * @throws Exception 执行异常
     */
    void execute(JobContext context) throws Exception;

}
