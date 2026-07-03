package com.mx.spring.security.adapter.impl;

import com.mx.spring.security.adapter.AbstractScanLoginCacheStoreAdapter;
import com.mx.spring.security.base.bean.ScanQrcode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: Redis 缓存实现的扫码登录存储适配器
 */
@RequiredArgsConstructor
public class RedisScanLoginCacheStoreAdapter extends AbstractScanLoginCacheStoreAdapter {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void cacheScanQrcode(String qrcodeKey, ScanQrcode scanQrcode) {
        int expireSeconds = (int) Math.max(1, (scanQrcode.getExpire() - System.currentTimeMillis()) / 1000);
        redisTemplate.opsForValue().set(qrcodeKey, scanQrcode, Duration.ofSeconds(expireSeconds));
    }

    @Override
    public ScanQrcode getScanQrcode(String qrcodeKey) {
        Object obj = redisTemplate.opsForValue().get(qrcodeKey);
        if (obj instanceof ScanQrcode) {
            return (ScanQrcode) obj;
        }
        return null;
    }

    @Override
    public void deleteScanQrcode(String qrcodeKey) {
        redisTemplate.delete(qrcodeKey);
    }

    @Override
    public void clearCache(long time) {
        // Redis 自带 TTL 过期，无需主动清理
    }
}
