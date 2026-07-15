package com.mx.spring.task.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 标注定时任务类，类必须实现 {@link com.mx.spring.task.core.IMxJob}
 * <p>
 * 已包含 {@link Component} 元注解，Spring 会自动将该类注册为 bean。
 *
 * @author mengxiang
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface MxJob {

    /**
     * 任务名称，唯一标识
     */
    String name();

    /**
     * Cron 表达式，默认为空时从配置文件读取
     */
    String cron() default "";

    /**
     * 是否项目启动后自动运行，默认 true
     */
    boolean autoStart() default true;

    /**
     * 首次执行延迟（秒），0 表示立即按 cron 调度
     */
    long initialDelay() default 0;

    /**
     * 任务描述
     */
    String description() default "";

}
