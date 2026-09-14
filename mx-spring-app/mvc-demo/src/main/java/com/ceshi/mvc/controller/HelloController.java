package com.ceshi.mvc.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.result.MxResult;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 演示 dev 单独提供的能力：路径前缀、参数校验、全局异常处理。
 */
@MxRestController
public class HelloController {

    /**
     * GET /mx/mvc/hello?name=xxx —— /mx/mvc 前缀来自 package-info 的 @MxRequestMapping
     */
    @GetMapping("/hello")
    public MxResult hello(@RequestParam @NotBlank(message = "name 不能为空") String name) {
        return MxResult.create(Code.SUCCESS).data("hello " + name);
    }

    /**
     * GET /mx/mvc/boom —— 异常由 dev 的通用 GlobalExceptionHandler 兜底
     */
    @GetMapping("/boom")
    public MxResult boom() {
        throw new IllegalStateException("演示异常");
    }
}
