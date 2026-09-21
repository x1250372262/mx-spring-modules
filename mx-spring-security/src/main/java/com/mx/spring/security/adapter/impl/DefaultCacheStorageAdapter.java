package com.mx.spring.security.adapter.impl;

import cn.hutool.core.convert.Convert;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mx.spring.security.adapter.ICacheStorageAdapter;
import com.mx.spring.security.base.bean.LoginUser;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2024/10/15.
 * @Time: 09:28.
 * @Description:
 */
public class DefaultCacheStorageAdapter implements ICacheStorageAdapter {

    /**
     * 存储数据的集合
     */
    public Cache<String, Object> dataMap = Caffeine.newBuilder().build();


    @Override
    public void cacheUser(String userKey, LoginUser loginUser) {
        dataMap.invalidate(userKey);
        dataMap.put(userKey, loginUser);
    }

    @Override
    public LoginUser getUser(String userKey) {
        Object data = dataMap.getIfPresent(userKey);
        return data != null ? (LoginUser) data : null;
    }

    @Override
    public void clearUser(String userKey) {
        dataMap.invalidate(userKey);
    }

    @Override
    public void lock(String lockKey, String loginId) {
        dataMap.put(lockKey, loginId);
    }

    @Override
    public void unlock(String lockKey) {
        dataMap.invalidate(lockKey);
    }

    @Override
    public boolean checkLock(String lockKey) {
        Object data = dataMap.getIfPresent(lockKey);
        return data != null;
    }

    @Override
    public void setDefaultPasswordKey(String defaultPasswordKey, String loginId) {
        dataMap.put(defaultPasswordKey, loginId);
    }

    @Override
    public void removeDefaultPasswordKey(String defaultPasswordKey) {
        dataMap.invalidate(defaultPasswordKey);
    }

    @Override
    public boolean checkDefaultPassword(String defaultPasswordKey) {
        Object data = dataMap.getIfPresent(defaultPasswordKey);
        return data != null;
    }

    @Override
    public List<String> permissionList(String permissionKey) {
        Object permissionObj = dataMap.getIfPresent(permissionKey);
        if (permissionObj == null) {
            return new ArrayList<>();
        }
        return Convert.toList(String.class, permissionObj);
    }

    @Override
    public void cachePermission(String permissionKey, List<String> permissionList) {
        dataMap.invalidate(permissionKey);
        dataMap.put(permissionKey, permissionList);
    }

    @Override
    public void clearPermission(String permissionKey) {
        dataMap.invalidate(permissionKey);
    }

    @Override
    public void set(String key, String value, long expireSeconds) {
        long expireAt = expireSeconds > 0 ? System.currentTimeMillis() + expireSeconds * 1000 : 0L;
        dataMap.put(key, new ExpireValue(value, expireAt));
    }

    @Override
    public String getAndDelete(String key) {
        Object data = dataMap.getIfPresent(key);
        if (data == null) {
            return null;
        }
        dataMap.invalidate(key);
        if (!(data instanceof ExpireValue expireValue)) {
            return null;
        }
        if (expireValue.expireAt() > 0 && expireValue.expireAt() <= System.currentTimeMillis()) {
            return null;
        }
        return expireValue.value();
    }

    /**
     * 带过期时间的缓存值（本地缓存无 TTL，读取时自行判断）
     */
    private record ExpireValue(String value, long expireAt) {
    }
}
