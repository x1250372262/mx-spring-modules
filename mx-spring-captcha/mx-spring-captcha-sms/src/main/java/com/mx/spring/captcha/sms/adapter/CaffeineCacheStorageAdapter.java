package com.mx.spring.captcha.sms.adapter;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mx.spring.captcha.sms.SmsBean;

import java.util.concurrent.TimeUnit;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 基于 Caffeine 的本地缓存适配器
 * <p>
 * expireAfterWrite(1, HOURS) 用于内存清理，防止过期条目堆积。
 * 业务层过期判断由 SmsCaptchaService.checkCode() 基于 SmsBean.expire 完成。
 */
public class CaffeineCacheStorageAdapter implements ICacheStorageAdapter {

    private final Cache<String, SmsBean> cache = Caffeine.newBuilder()
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build();

    @Override
    public void put(String key, SmsBean smsBean) {
        cache.put(key, smsBean);
    }

    @Override
    public SmsBean get(String key) {
        return cache.getIfPresent(key);
    }

    @Override
    public void delete(String key) {
        cache.invalidate(key);
    }
}
