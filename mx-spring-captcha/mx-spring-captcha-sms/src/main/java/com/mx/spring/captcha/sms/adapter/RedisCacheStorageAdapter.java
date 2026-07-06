package com.mx.spring.captcha.sms.adapter;

import com.mx.spring.captcha.sms.SmsBean;
import com.mx.spring.dev.support.json.JSON;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 基于 Redis 的缓存适配器
 * put 时使用 SETEX，TTL = smsBean.expire - 当前时间，到期后 Redis 自动删除 key。
 */
public class RedisCacheStorageAdapter implements ICacheStorageAdapter {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisCacheStorageAdapter(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void put(String key, SmsBean smsBean) {
        // smsBean.expire 是绝对过期时间戳（毫秒），计算剩余秒数作为 Redis key 的 TTL
        long ttl = (smsBean.getExpire() - System.currentTimeMillis()) / 1000;
        if (ttl < 1) {
            ttl = 1;
        }
        redisTemplate.opsForValue().set(key, smsBean, Duration.ofSeconds(ttl));
    }

    @Override
    public SmsBean get(String key) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof SmsBean) {
            return (SmsBean) value;
        }
        // Jackson 反序列化后可能是 LinkedHashMap，需要手动转换
        return JSON.parseObject(JSON.toJSONString(value), SmsBean.class);
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }
}
