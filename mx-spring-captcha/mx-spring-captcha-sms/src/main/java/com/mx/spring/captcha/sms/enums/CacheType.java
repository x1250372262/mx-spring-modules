package com.mx.spring.captcha.sms.enums;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 短信验证码缓存类型
 */
public enum CacheType {
    /**
     * Caffeine 本地缓存
     */
    LOCAL,
    /**
     * Redis 缓存
     */
    REDIS
}
