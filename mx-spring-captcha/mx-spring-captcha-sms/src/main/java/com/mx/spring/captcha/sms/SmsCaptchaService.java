package com.mx.spring.captcha.sms;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.captcha.sms.adapter.ICacheStorageAdapter;
import com.mx.spring.captcha.sms.enums.CacheType;
import com.mx.spring.dev.result.MxResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.concurrent.TimeUnit;

import static com.mx.spring.captcha.sms.code.SmsCaptchaCode.CODE_ERROR;
import static com.mx.spring.captcha.sms.code.SmsCaptchaCode.EXPIRE_ERROR;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 短信验证码服务
 */
@Slf4j
public class SmsCaptchaService {

    private static final String DEFAULT_CACHE_KEY = "mxCaptchaSms:{}";
    private static final int DEFAULT_CODE_LENGTH = 6;
    private static final int MIN_CODE_LENGTH = 4;

    private final ICacheStorageAdapter localAdapter;
    private final ICacheStorageAdapter redisAdapter;

    public SmsCaptchaService(ICacheStorageAdapter localAdapter, ICacheStorageAdapter redisAdapter) {
        this.localAdapter = localAdapter;
        this.redisAdapter = redisAdapter;
    }

    private ICacheStorageAdapter adapter(CacheType type) {
        if (type == CacheType.REDIS) {
            if (redisAdapter == null) {
                log.warn("Redis 未配置，降级使用本地缓存");
                return localAdapter;
            }
            return redisAdapter;
        }
        return localAdapter;
    }

    // ==================== 验证码生成 ====================

    public String createCode(int num) {
        return RandomUtil.randomString(Math.max(num, MIN_CODE_LENGTH));
    }

    public String createCode() {
        return createCode(DEFAULT_CODE_LENGTH);
    }

    // ==================== 缓存验证码 ====================

    /**
     * 指定缓存类型
     */
    public SmsBean cacheCode(CacheType type, String key, String mobile, String code, long minutes) {
        if (StringUtils.isBlank(mobile) || StringUtils.isBlank(code)) {
            return null;
        }
        if (StringUtils.isBlank(key)) {
            key = StrUtil.format(DEFAULT_CACHE_KEY, mobile);
        }
        SmsBean bean = new SmsBean(code, mobile, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(minutes));
        adapter(type).put(key, bean);
        return bean;
    }

    /**
     * 指定 key，使用默认 LOCAL 缓存
     */
    public SmsBean cacheCode(String key, String mobile, String code, long minutes) {
        return cacheCode(CacheType.LOCAL, key, mobile, code, minutes);
    }

    /**
     * 指定缓存类型
     */
    public SmsBean cacheCode(CacheType type, String mobile, String code, long minutes) {
        return cacheCode(type, null, mobile, code, minutes);
    }

    /**
     * 使用默认 key + 默认 LOCAL 缓存
     */
    public SmsBean cacheCode(String mobile, String code, long minutes) {
        return cacheCode(CacheType.LOCAL, StrUtil.format(DEFAULT_CACHE_KEY, mobile), mobile, code, minutes);
    }

    // ==================== 校验验证码 ====================

    /**
     * 指定缓存类型
     */
    public MxResult checkCode(CacheType type, String key, String mobile, String code) {
        if (StringUtils.isBlank(mobile) || StringUtils.isBlank(code)) {
            return MxResult.create(CODE_ERROR);
        }
        if (StringUtils.isBlank(key)) {
            key = StrUtil.format(DEFAULT_CACHE_KEY, mobile);
        }
        ICacheStorageAdapter adapter = adapter(type);
        SmsBean bean = adapter.get(key);
        if (bean == null) {
            return MxResult.create(CODE_ERROR);
        }
        if (!code.equals(bean.getCode())) {
            return MxResult.create(CODE_ERROR);
        }
        // 手动检查过期时间，区分"验证码错误"和"验证码已过期"
        if (bean.getExpire() > 0 && System.currentTimeMillis() > bean.getExpire()) {
            //过期了也删除
            adapter.delete(key);
            return MxResult.create(EXPIRE_ERROR);
        }
        //验证成功删除
        adapter.delete(key);
        return MxResult.ok();
    }

    /**
     * 不指定 key，使用默认 LOCAL 缓存
     */
    public MxResult checkCode(CacheType type, String mobile, String code) {
        return checkCode(type, null, mobile, code);
    }

    /**
     * 指定 key，使用默认 LOCAL 缓存
     */
    public MxResult checkCode(String key, String mobile, String code) {
        return checkCode(CacheType.LOCAL, key, mobile, code);
    }

    /**
     * 使用默认 key + 默认 LOCAL 缓存
     */
    public MxResult checkCode(String mobile, String code) {
        return checkCode(CacheType.LOCAL, StrUtil.format(DEFAULT_CACHE_KEY, mobile), mobile, code);
    }
}
