package com.mx.spring.security.satoken.cache;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.auto.SaTokenDaoByObjectFollowString;
import cn.dev33.satoken.util.SaFoxUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@RequiredArgsConstructor
public class RedisDao implements SaTokenDaoByObjectFollowString, SaTokenDao {

    private final StringRedisTemplate stringRedisTemplate;

    private final String CACHE_NAME = "saTokenCache:{}";

    /**
     * 获取Value，如无返空
     *
     * @param key
     * @return
     */
    @Override
    public String get(String key) {
        try {
            key = StrUtil.format(CACHE_NAME, key);
            return stringRedisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 写入Value，并设定存活时间 (单位: 秒)
     *
     * @param key
     * @param value
     * @param timeout
     */
    @Override
    public void set(String key, String value, long timeout) {
        if (timeout == 0 || timeout <= SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        key = StrUtil.format(CACHE_NAME, key);
        try {
            if (timeout == SaTokenDao.NEVER_EXPIRE) {
                stringRedisTemplate.opsForValue().set(key, value);
            } else {
                stringRedisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 修改指定key-value键值对 (过期时间不变)
     *
     * @param key
     * @param value
     */
    @Override
    public void update(String key, String value) {
        long expireMs = stringRedisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
        // -2 = 无此键
        if (expireMs == SaTokenDao.NOT_VALUE_EXPIRE) {
            return;
        }
        key = StrUtil.format(CACHE_NAME, key);
        // -1 = 永不过期
        if (expireMs == SaTokenDao.NEVER_EXPIRE) {
            stringRedisTemplate.opsForValue().set(key, value);
        } else {
            stringRedisTemplate.opsForValue().set(key, value, expireMs, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 删除Value
     *
     * @param key
     */
    @Override
    public void delete(String key) {
        key = StrUtil.format(CACHE_NAME, key);
        stringRedisTemplate.delete(key);
    }

    /**
     * 获取Value的剩余存活时间 (单位: 秒)
     *
     * @param key
     * @return
     */
    @Override
    public long getTimeout(String key) {
        key = StrUtil.format(CACHE_NAME, key);
        return stringRedisTemplate.getExpire(key);
    }

    /**
     * 修改Value的剩余存活时间 (单位: 秒)
     *
     * @param key
     * @param timeout
     */
    @Override
    public void updateTimeout(String key, long timeout) {
        key = StrUtil.format(CACHE_NAME, key);
        //判断是否想要设置为永久
        if (timeout == SaTokenDao.NEVER_EXPIRE) {
            long expire = getTimeout(key);
            if (expire != SaTokenDao.NEVER_EXPIRE) {
                // 如果尚未被设置为永久，那么再次set一次
                this.set(key, this.get(key), timeout);
            }
            return;
        }
        stringRedisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }


    /**
     * 搜索数据
     *
     * @param prefix   前缀
     * @param keyword  关键字
     * @param start    开始处索引
     * @param size     获取数量  (-1代表从start处一直取到末尾)
     * @param sortType 排序类型（true=正序，false=反序）
     * @return
     */
    @Override
    public List<String> searchData(String prefix, String keyword, int start, int size, boolean sortType) {

        Set<String> keys = stringRedisTemplate.keys(prefix + "*" + keyword + "*");
        List<String> list = new ArrayList<>(keys);
        return SaFoxUtil.searchList(list, start, size, sortType);
    }


}
