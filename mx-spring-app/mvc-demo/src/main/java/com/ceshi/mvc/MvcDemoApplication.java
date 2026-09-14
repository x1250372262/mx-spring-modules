package com.ceshi.mvc;

import com.mx.spring.dev.annotation.MxSpringBootApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 纯 MVC 示例：只依赖 mx-spring-dev，不引入 mx-spring-security。
 */
@MxSpringBootApplication
@ComponentScan(basePackages = "com.ceshi.mvc")
public class MvcDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MvcDemoApplication.class, args);
    }
}
