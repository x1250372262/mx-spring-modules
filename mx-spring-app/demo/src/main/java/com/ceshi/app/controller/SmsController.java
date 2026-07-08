//package com.ceshi.app.controller;
//
//import com.mx.spring.dev.annotation.MxRestController;
//import com.mx.spring.dev.result.MxResult;
//import com.mx.spring.dev.support.json.JSONObject;
//import com.mx.spring.security.base.annotation.NoLogin;
//import com.mx.spring.sms.SmsService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//
/// **
// * @Author: xujianpeng.
// * @Date 2026/7/6.
// * @Time: 15:24.
// * @Description:
// */
//@MxRestController
//@RequestMapping("/sms")
//@RequiredArgsConstructor
//@NoLogin
//public class SmsController {
//
//    private final SmsService smsService;
//
/// /    private final SmsCaptchaService smsCaptchaService;
//
//    @PostMapping("/test")
//    public MxResult test(String text){
//        //网建短信
/// /        return smsService.send("mobile","验证码是123456，请于15分钟内填写，如非本人操作，请忽略本短信。");
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("code","123456");
//       return smsService.send("mobile", "code",jsonObject);
//    }
//
//
/// /    @PostMapping("/send/code")
/// /    public MxResult sendCode(){
/// /        SmsBean smsBean = smsCaptchaService.cacheCode(CacheType.REDIS,"mobile", "123456",5);
/// /        return MxResult.okData(smsBean);
/// /    }
/// /
/// /    @PostMapping("/check/code")
/// /    public MxResult checkCode(String code){
/// /        return smsCaptchaService.checkCode(CacheType.REDIS,"mobile", code);
/// /    }
//}
