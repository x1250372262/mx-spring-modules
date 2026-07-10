package com.mx.spring.dev.annotation;

import java.lang.annotation.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: URL 路径前缀注解，放在 package-info.java 上，为当前包及其子包的所有 Controller 统一添加 URL 前缀.
 */
@Target(ElementType.PACKAGE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MxRequestMapping {

    /**
     * URL 前缀
     */
    String value();
}
