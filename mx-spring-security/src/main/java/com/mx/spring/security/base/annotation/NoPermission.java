package com.mx.spring.security.base.annotation;

import java.lang.annotation.*;

/**
 * 不需要权限验证注解。
 * 标注此注解的方法或类在请求时不需要进行权限验证，仅需登录即可访问。
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoPermission {
}
