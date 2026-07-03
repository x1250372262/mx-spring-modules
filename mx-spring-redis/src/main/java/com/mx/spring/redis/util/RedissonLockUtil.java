package com.mx.spring.redis.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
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

    private static final long DEFAULT_WAIT_TIME = 3;
    private static final long DEFAULT_LEASE_TIME = 10;

    private final RedissonClient redissonClient;

    // ============================== 分布式锁 ==============================

    public <T> T executeWithLock(String lockKey, Supplier<T> supplier) {
        return doWithLock(() -> redissonClient.getLock(lockKey),
                DEFAULT_WAIT_TIME, DEFAULT_LEASE_TIME, "分布式锁", lockKey, supplier);
    }

    public void executeWithLock(String lockKey, Runnable runnable) {
        executeWithLock(lockKey, () -> {
            runnable.run();
            return null;
        });
    }

    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime, Supplier<T> supplier) {
        return doWithLock(() -> redissonClient.getLock(lockKey),
                waitTime, leaseTime, "分布式锁", lockKey, supplier);
    }

    // ============================== 公平锁 ==============================

    public <T> T executeWithFairLock(String lockKey, Supplier<T> supplier) {
        return doWithLock(() -> redissonClient.getFairLock(lockKey),
                DEFAULT_WAIT_TIME, DEFAULT_LEASE_TIME, "公平锁", lockKey, supplier);
    }

    // ============================== 读写锁 ==============================

    public <T> T executeWithReadLock(String lockKey, Supplier<T> supplier) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(lockKey);
        return doWithLock(rwLock::readLock,
                DEFAULT_WAIT_TIME, DEFAULT_LEASE_TIME, "读锁", lockKey, supplier);
    }

    public <T> T executeWithWriteLock(String lockKey, Supplier<T> supplier) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(lockKey);
        return doWithLock(rwLock::writeLock,
                DEFAULT_WAIT_TIME, DEFAULT_LEASE_TIME, "写锁", lockKey, supplier);
    }

    // ============================== 内部模板 ==============================

    private <T> T doWithLock(Supplier<RLock> lockSupplier, long waitTime, long leaseTime,
                             String lockType, String lockKey, Supplier<T> supplier) {
        RLock lock = lockSupplier.get();
        try {
            if (!lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                throw new RuntimeException("获取" + lockType + "失败: " + lockKey);
            }
            log.debug("获取{}成功: {}", lockType, lockKey);
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取" + lockType + "被中断: " + lockKey, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("释放{}: {}", lockType, lockKey);
            }
        }
    }
}
