package com.mx.spring.redis.annotation;

import com.mx.spring.redis.exception.RedisLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/6.
 * @Time: 13:24.
 * @Description:
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@ConditionalOnClass(RedissonClient.class)
@ConditionalOnBean(RedissonClient.class)
public class MxLockAspect {

    private final RedissonClient redissonClient;

    private final ExpressionParser parser =
            new SpelExpressionParser();

    private final DefaultParameterNameDiscoverer discoverer =
            new DefaultParameterNameDiscoverer();

    @Around("@annotation(mxLock)")
    public Object around(ProceedingJoinPoint joinPoint, MxLock mxLock) throws Throwable {
        String lockKey = parseKey(joinPoint, mxLock);
        RLock lock = redissonClient.getLock(lockKey);
        boolean success;
        try {
            if (mxLock.leaseTime() <= 0) {
                success = lock.tryLock(mxLock.waitTime(), mxLock.timeUnit());
            } else {
                success = lock.tryLock(mxLock.waitTime(), mxLock.leaseTime(), mxLock.timeUnit());
            }
            if (!success) {
                throw new RedisLockException(mxLock.message());
            }
            log.trace("获取分布式锁成功：{}", lockKey);
            return joinPoint.proceed();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RedisLockException("获取分布式锁被中断：" + lockKey, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.trace("释放分布式锁：{}", lockKey);
            }
        }
    }

    private String parseKey(ProceedingJoinPoint joinPoint, MxLock mxLock) {
        Method method = ((org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature()).getMethod();
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(joinPoint.getTarget(), method, joinPoint.getArgs(), discoverer);
        String key = parser.parseExpression(mxLock.key()).getValue(context, String.class);
        if (StringUtils.isBlank(key)) {
            throw new RedisLockException("解析锁Key失败");
        }
        if (StringUtils.isNotBlank(mxLock.prefix())) {
            key = mxLock.prefix() + key;
        }
        return "mx:lock:" + key;
    }
}
