package com.mx.spring.redis.util;

import com.mx.spring.redis.enums.LockType;
import com.mx.spring.redis.exception.RedisLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 分布式锁工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedissonLockUtil {

    /**
     * 默认等待时间（秒）
     */
    private static final long DEFAULT_WAIT_TIME = 3;

    private final RedissonClient redissonClient;

    // ==================================================
    // 分布式锁
    // ==================================================

    public <T> T executeWithLock(String lockKey, Supplier<T> supplier) {
        return doWithLock(() -> redissonClient.getLock(lockKey), DEFAULT_WAIT_TIME, null, LockType.DISTRIBUTED, lockKey, supplier);
    }

    public void executeWithLock(String lockKey, Runnable runnable) {
        executeWithLock(lockKey, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 指定过期时间
     */
    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime, Supplier<T> supplier) {
        return doWithLock(() -> redissonClient.getLock(lockKey), waitTime, leaseTime, LockType.DISTRIBUTED, lockKey, supplier);
    }

    /**
     * 尝试获取锁，获取失败返回 null
     */
    public <T> T tryExecuteWithLock(String lockKey, Supplier<T> supplier) {
        return tryExecuteWithLock(lockKey, DEFAULT_WAIT_TIME, supplier);
    }

    public <T> T tryExecuteWithLock(String lockKey, long waitTime, Supplier<T> supplier) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(waitTime, TimeUnit.SECONDS)) {
                return null;
            }
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RedisLockException("获取分布式锁被中断：" + lockKey, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    // ==================================================
    // 公平锁
    // ==================================================

    public <T> T executeWithFairLock(String lockKey, Supplier<T> supplier) {
        return doWithLock(() -> redissonClient.getFairLock(lockKey), DEFAULT_WAIT_TIME, null, LockType.FAIR, lockKey, supplier);
    }

    // ==================================================
    // 读锁
    // ==================================================

    public <T> T executeWithReadLock(String lockKey, Supplier<T> supplier) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(lockKey);
        return doWithLock(rwLock::readLock, DEFAULT_WAIT_TIME, null, LockType.READ, lockKey, supplier);
    }

    // ==================================================
    // 写锁
    // ==================================================

    public <T> T executeWithWriteLock(String lockKey, Supplier<T> supplier) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(lockKey);
        return doWithLock(rwLock::writeLock, DEFAULT_WAIT_TIME, null, LockType.WRITE, lockKey, supplier);
    }

    // ==================================================
    // 模板方法
    // ==================================================

    private <T> T doWithLock(Supplier<RLock> lockSupplier, long waitTime, Long leaseTime, LockType lockType, String lockKey, Supplier<T> supplier) {
        RLock lock = lockSupplier.get();
        try {
            boolean success;
            if (leaseTime == null || leaseTime <= 0) {
                // 使用看门狗
                success = lock.tryLock(waitTime, TimeUnit.SECONDS);
            } else {
                success = lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
            }
            if (!success) {
                throw new RedisLockException("获取" + lockType.getDescription() + "失败：" + lockKey);
            }
            log.trace("获取{}成功：{}", lockType.getDescription(), lockKey);
            return supplier.get();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RedisLockException("获取" + lockType.getDescription() + "被中断：" + lockKey, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.trace("释放{}：{}", lockType.getDescription(), lockKey);
            }
        }
    }
}
