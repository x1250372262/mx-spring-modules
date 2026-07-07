package com.mx.spring.redis;

import com.mx.spring.dev.support.json.JSON;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/7.
 * @Time: 17:06.
 * @Description:
 */
@Component
@RequiredArgsConstructor
public class RedisApi {

    private final StringRedisTemplate redisTemplate;

    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, JSON.toJSONString(value));
    }

    public <T> T get(String key, Class<T> clazz) {
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return JSON.parseObject(value, clazz);
    }

    public void set(String key, Object value, Duration timeout) {
        redisTemplate.opsForValue().set(key, JSON.toJSONString(value), timeout);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }
}
