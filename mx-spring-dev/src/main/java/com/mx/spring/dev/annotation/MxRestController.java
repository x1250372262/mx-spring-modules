package com.mx.spring.dev.annotation;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.lang.annotation.*;

/**
 * @Author: mengxiang.
 * @Date 2026/7/3.
 * @Time: 14:30.
 * @Description:
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestController
@Validated
public @interface MxRestController {
}
