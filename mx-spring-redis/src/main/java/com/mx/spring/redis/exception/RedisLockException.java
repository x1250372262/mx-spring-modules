package com.mx.spring.redis.exception;

/**
 * @Author: mengxiang.
 * @Date 2026/7/6.
 * @Time: 13:16.
 * @Description:
 */
public class RedisLockException  extends RuntimeException {

    public RedisLockException(String message) {
        super(message);
    }

    public RedisLockException(String message, Throwable cause) {
        super(message, cause);
    }
}
