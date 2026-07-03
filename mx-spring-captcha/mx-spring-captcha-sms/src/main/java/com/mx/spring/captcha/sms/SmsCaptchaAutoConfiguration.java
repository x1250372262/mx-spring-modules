package com.mx.spring.captcha.sms;

import com.mx.spring.captcha.sms.adapter.CaffeineCacheStorageAdapter;
import com.mx.spring.captcha.sms.adapter.ICacheStorageAdapter;
import com.mx.spring.captcha.sms.adapter.RedisCacheStorageAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 短信验证码模块自动装配
 * Caffeine 本地缓存、Redis 缓存同时可用，调用方通过 CacheType 按需选择
 */
@Slf4j
@AutoConfiguration
public class SmsCaptchaAutoConfiguration {

    @Bean
    public ICacheStorageAdapter caffeineCacheStorageAdapter() {
        return new CaffeineCacheStorageAdapter();
    }

    @Bean
    public ICacheStorageAdapter redisCacheStorageAdapter(RedisTemplate<String, Object> redisTemplate) {
        return new RedisCacheStorageAdapter(redisTemplate);
    }

    @Bean
    public SmsCaptchaService smsCaptchaService(ICacheStorageAdapter caffeineCacheStorageAdapter,
                                               ICacheStorageAdapter redisCacheStorageAdapter) {
        return new SmsCaptchaService(caffeineCacheStorageAdapter, redisCacheStorageAdapter);
    }
}
