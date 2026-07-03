package com.mx.spring.dev.support.validate.json;

import jakarta.validation.Constraint;

import java.lang.annotation.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: JSON 格式校验注解
 */
@Documented
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = JsonValidator.class)
public @interface VJson {

    /**
     * JSON 类型
     */
    Type type() default Type.ANY;

    /**
     * 错误消息
     */
    String message() default "不是有效的 JSON 格式";

    enum Type {

        /**
         * JSON 对象
         */
        OBJECT,

        /**
         * JSON 数组
         */
        ARRAY,

        /**
         * 任意 JSON 类型，对象或数组都可以
         */
        ANY

    }
}
