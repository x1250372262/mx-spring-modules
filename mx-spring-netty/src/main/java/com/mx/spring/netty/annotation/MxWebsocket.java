package com.mx.spring.netty.annotation;

import java.lang.annotation.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: websocket注解
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MxWebsocket {

    /**
     * websocket路径
     */
    String mapping();

}
