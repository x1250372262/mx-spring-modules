package com.mx.spring.dev.annotation;

import java.lang.annotation.*;

/**
 * @Author: mengxiang.
 * @Date 2026/7/8.
 * @Time: 11:28.
 * @Description: 忽略统一响应包装。可标注在 Controller 或方法上。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IgnoreResponseAdvice {
}
