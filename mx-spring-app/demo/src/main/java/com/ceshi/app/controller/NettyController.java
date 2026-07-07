package com.ceshi.app.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.netty.Netty;
import com.mx.spring.security.base.annotation.NoLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxRestController
@RequestMapping("/netty")
@NoLogin
@RequiredArgsConstructor
public class NettyController {

    private final Netty netty;

    @GetMapping("/test")
    public MxResult test() {
        netty.clientManager().connectAll();
        return MxResult.ok();
    }

}
