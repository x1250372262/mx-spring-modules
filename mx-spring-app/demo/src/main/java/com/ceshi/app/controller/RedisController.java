//package com.ceshi.app.controller;
//
//import com.mx.spring.dev.annotation.MxRestController;
//import com.mx.spring.dev.result.MxResult;
//import com.mx.spring.dev.support.qrcode.QrCodeFactory;
//import com.mx.spring.dev.support.qrcode.bean.QrCodeResult;
//import com.mx.spring.redis.RedisApi;
//import com.mx.spring.security.base.annotation.NoLogin;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//
//import java.util.Map;
//
///**
// * @Author: mengxiang.
// * @Date 2026/06/26.
// * @Time: 12:00.
// * @Description: 全局异常处理
// */
//@MxRestController
//@RequestMapping("/redis")
//@NoLogin
//@RequiredArgsConstructor
//public class RedisController {
//
//    private final RedisApi redisApi;
//
//    @GetMapping("/test")
//    public MxResult test() {
//        redisApi.set("mx:str","测试");
//        return MxResult.okData(redisApi.get("mx:str"));
//    }
//
//    @GetMapping("/send")
//    public MxResult send() {
//        redisApi.sendStream("mx:stream", Map.of("test","测试"));
//        return MxResult.ok();
//    }
//
//}
