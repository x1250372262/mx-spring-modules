package com.mx.spring.security.adapter.impl;

import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.security.adapter.ICacheStorageAdapter;
import com.mx.spring.security.base.bean.LoginUser;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2024/10/15.
 * @Time: 09:28.
 * @Description:
 */
@RequiredArgsConstructor
public class RedisCacheStorageAdapter implements ICacheStorageAdapter {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void cacheUser(String userKey, LoginUser loginUser) {
        redisTemplate.delete(userKey);
        redisTemplate.opsForValue().set(userKey, JSON.toJSONString(loginUser));
    }

    @Override
    public LoginUser getUser(String userKey) {
        String json = (String) redisTemplate.opsForValue().get(userKey);
        return JSON.parseObject(json, LoginUser.class);
    }

    @Override
    public void clearUser(String userKey) {
        redisTemplate.delete(userKey);
    }

    @Override
    public void lock(String lockKey, String loginId) {
        redisTemplate.opsForValue().set(lockKey, loginId);
    }

    @Override
    public void unlock(String lockKey) {
        redisTemplate.delete(lockKey);
    }

    @Override
    public boolean checkLock(String lockKey) {
        return redisTemplate.opsForValue().get(lockKey) != null;
    }

    @Override
    public void setDefaultPasswordKey(String defaultPasswordKey, String loginId) {
        redisTemplate.opsForValue().set(defaultPasswordKey, loginId);
    }

    @Override
    public void removeDefaultPasswordKey(String defaultPasswordKey) {
        redisTemplate.delete(defaultPasswordKey);
    }

    @Override
    public boolean checkDefaultPassword(String defaultPasswordKey) {
        return redisTemplate.opsForValue().get(defaultPasswordKey) != null;
    }

    @Override
    public List<String> permissionList(String permissionKey) {
        String permissionStr = (String) redisTemplate.opsForValue().get(permissionKey);
        if (StringUtils.isBlank(permissionStr)) {
            return new ArrayList<>();
        }
        return JSON.parseArray(permissionStr, String.class);
    }

    @Override
    public void cachePermission(String permissionKey, List<String> permissionList) {
        redisTemplate.delete(permissionKey);
        redisTemplate.opsForValue().set(permissionKey, JSON.toJSONString(permissionList));
    }

    @Override
    public void clearPermission(String permissionKey) {
        redisTemplate.delete(permissionKey);
    }

    @Override
    public void set(String key, String value, long expireSeconds) {
        if (expireSeconds > 0) {
            redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(expireSeconds));
        } else {
            redisTemplate.opsForValue().set(key, value);
        }
    }

    @Override
    public String getAndDelete(String key) {
        Object value = redisTemplate.opsForValue().getAndDelete(key);
        return value == null ? null : String.valueOf(value);
    }
}
