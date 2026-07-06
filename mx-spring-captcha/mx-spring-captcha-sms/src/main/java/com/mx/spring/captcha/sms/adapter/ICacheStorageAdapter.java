package com.mx.spring.captcha.sms.adapter;

import com.mx.spring.captcha.sms.SmsBean;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 验证码存储适配器接口
 */
public interface ICacheStorageAdapter {

    void put(String key, SmsBean smsBean);

    SmsBean get(String key);

    void delete(String key);
}
