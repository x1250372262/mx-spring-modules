package com.mx.spring.security.base.annotation;

import com.mx.spring.security.base.enums.OperationType;
import org.apache.commons.lang3.StringUtils;

import java.lang.annotation.*;

/**
 * @Author: mengxiang.
 * @create: 2022-04-20 00:00
 * @Description: 操作日志注解
 */
@Documented
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {

    /**
     * 标题
     */
    String title() default StringUtils.EMPTY;

    /**
     * i18nKey
     *
     * @return
     */
    String i18nKey() default StringUtils.EMPTY;

    /**
     * 功能
     */
    OperationType operationType() default OperationType.UNKNOWN;

}
