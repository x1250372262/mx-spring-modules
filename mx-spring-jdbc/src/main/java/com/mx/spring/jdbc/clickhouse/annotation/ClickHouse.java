package com.mx.spring.jdbc.clickhouse.annotation;


import com.baomidou.dynamic.datasource.annotation.DS;

import java.lang.annotation.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: clickhouse数据源注解
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@DS("clickHouse")
public @interface ClickHouse {
}
