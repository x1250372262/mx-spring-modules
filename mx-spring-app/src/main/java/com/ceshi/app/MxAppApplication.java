package com.ceshi.app;

import com.mx.spring.security.base.annotation.MxSpringBootApplication;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxSpringBootApplication
@ComponentScan(basePackages = "com.ceshi")
@Slf4j
@MapperScan(basePackages = "com.ceshi.app.mapper")
public class MxAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(MxAppApplication.class, args);
    }
}
