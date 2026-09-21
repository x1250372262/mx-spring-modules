package com.mx.spring.security.base.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.stp.StpInterface;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.adapter.AbstractScanLoginCacheStoreAdapter;
import com.mx.spring.security.adapter.ICacheStorageAdapter;
import com.mx.spring.security.adapter.impl.DefaultCacheStorageAdapter;
import com.mx.spring.security.adapter.impl.DefaultScanLoginCacheStoreAdapter;
import com.mx.spring.security.adapter.impl.RedisCacheStorageAdapter;
import com.mx.spring.security.adapter.impl.RedisScanLoginCacheStoreAdapter;
import com.mx.spring.security.handler.ILoginHandler;
import com.mx.spring.security.handler.IResourceHandler;
import com.mx.spring.security.handler.IUserHandler;
import com.mx.spring.security.handler.impl.DefaultLoginHandler;
import com.mx.spring.security.handler.impl.DefaultResourceHandler;
import com.mx.spring.security.handler.impl.DefaultUserHandler;
import com.mx.spring.security.satoken.cache.DefaultDao;
import com.mx.spring.security.satoken.cache.DefaultStp;
import com.mx.spring.security.satoken.cache.RedisDao;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration
public class SecurityAutoConfiguration {

    // =========================
    // Scan Login Cache Store
    // =========================

    @Bean
    @ConditionalOnMissingBean(AbstractScanLoginCacheStoreAdapter.class)
    @ConditionalOnProperty(name = "mx.security.scan-login.enabled", havingValue = "true")
    public AbstractScanLoginCacheStoreAdapter defaultScanLoginCacheStoreAdapter(
            MxSecurityConfig config) {
        return new DefaultScanLoginCacheStoreAdapter(
                config.getScanLogin().getQrCodeExpire()
        );
    }

    // =========================
    // Cache Storage
    // =========================

    @Bean
    @ConditionalOnMissingBean(ICacheStorageAdapter.class)
    public ICacheStorageAdapter defaultCacheStoreAdapter() {
        return new DefaultCacheStorageAdapter();
    }

    // =========================
    // SaToken DAO
    // =========================

    @Bean
    @ConditionalOnMissingBean(SaTokenDao.class)
    public SaTokenDao defaultDao() {
        return new DefaultDao();
    }

    // =========================
    // Redis 相关 Bean（仅在 spring-data-redis 存在时加载）
    // =========================

    @Bean
    @ConditionalOnMissingBean(IResourceHandler.class)
    public IResourceHandler defaultResourceHandler() {
        return new DefaultResourceHandler();
    }

    // =========================
    // Handler 默认实现
    // =========================

    @Bean
    @ConditionalOnMissingBean(ILoginHandler.class)
    public ILoginHandler defaultLoginHandler() {
        return new DefaultLoginHandler();
    }

    @Bean
    @ConditionalOnMissingBean(IUserHandler.class)
    public IUserHandler defaultUserHandler() {
        return new DefaultUserHandler();
    }

    @Bean
    public StpInterface defaultStp(SaUtil saUtil) {
        return new DefaultStp(saUtil);
    }

    // =========================
    // StpInterface
    // =========================

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(value = {RedisTemplate.class, StringRedisTemplate.class})
    static class RedisConfiguration {

        @Bean
        @ConditionalOnProperty(
                name = "mx.security.scan-login.cache-store",
                havingValue = "redis"
        )
        @ConditionalOnExpression("${mx.security.scan-login.enabled:false}")
        public AbstractScanLoginCacheStoreAdapter redisScanLoginCacheStoreAdapter(
                RedisTemplate<String, Object> redisTemplate) {
            return new RedisScanLoginCacheStoreAdapter(redisTemplate);
        }

        @Bean
        @ConditionalOnProperty(
                name = "mx.security.cache-store",
                havingValue = "redis"
        )
        public ICacheStorageAdapter redisCacheStoreAdapter(
                RedisTemplate<String, Object> redisTemplate) {
            return new RedisCacheStorageAdapter(redisTemplate);
        }

        @Bean
        @ConditionalOnProperty(
                name = "mx.security.cache-store",
                havingValue = "redis"
        )
        public SaTokenDao redisDao(StringRedisTemplate stringRedisTemplate) {
            return new RedisDao(stringRedisTemplate);
        }
    }
}
