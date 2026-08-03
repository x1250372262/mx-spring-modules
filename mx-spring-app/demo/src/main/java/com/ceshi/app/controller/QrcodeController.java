package com.ceshi.app.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.qrcode.QrCodeFactory;
import com.mx.spring.dev.support.qrcode.bean.QrCodeResult;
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
@RequestMapping("/qrcode")
@NoLogin
@RequiredArgsConstructor
public class QrcodeController {

    private final QrCodeFactory qrCodeFactory;

    @GetMapping("/test")
    public MxResult test() {
        QrCodeResult qrCodeResult = qrCodeFactory.setRegenerate(false).create("你好",200,200);
        return MxResult.okData(qrCodeResult);
    }

}
