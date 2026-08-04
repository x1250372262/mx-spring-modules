package com.mx.spring.redis.exception;

import com.mx.spring.dev.exception.MxException;

/**
 * 分布式锁异常
 *
 * @author mengxiang
 */
public class RedisLockException extends MxException {

    public RedisLockException(String message) {
        super(message);
    }

    public RedisLockException(String message, Throwable cause) {
        super(message, cause);
    }
}
