package com.mx.spring.captcha.sms.adapter;

import com.mx.spring.captcha.sms.SmsBean;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 验证码存储适配器接口
 */
public interface ICacheStorageAdapter {

    /**
     * 缓存验证码
     *
     * @param key
     * @param smsBean
     */
    void put(String key, SmsBean smsBean);

    /**
     * 获取验证码
     *
     * @param key
     * @return
     */
    SmsBean get(String key);

    /**
     * 删除验证码
     *
     * @param key
     */
    void delete(String key);
}
