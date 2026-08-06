package com.ceshi.app.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxRestClient;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.annotation.NoLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxRestController
@RequestMapping("/http")
@NoLogin
@RequiredArgsConstructor
public class HttpController {

    private final MxRestClient mxRestClient;

    @GetMapping("/test")
    public MxResult test() {
        return mxRestClient.get("http://localhost:8080/mx/demo/product/detail",Map.of("id","05cd796e831a4915bb22e1cc68822849"));
    }

    @GetMapping("/test1")
    public MxResult test1() {
        return mxRestClient.post("http://localhost:8080/mx/demo/product/detail/post",Map.of("id","05cd796e831a4915bb22e1cc68822849"));
    }


}
