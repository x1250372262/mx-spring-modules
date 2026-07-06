package com.mx.spring.redis.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * @Author: mengxiang.
 * @Date 2026/7/6.
 * @Time: 13:23.
 * @Description:
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MxLock {

    /**
     * key前缀
     */
    String prefix() default "";

    /**
     * SpEL表达式
     */
    String key();

    /**
     * 等待时间
     */
    long waitTime() default 3;

    /**
     * 锁过期时间
     * <=0 表示使用看门狗
     */
    long leaseTime() default -1;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 获取锁失败提示
     */
    String message() default "系统繁忙，请稍后重试";
}
