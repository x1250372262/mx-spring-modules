package com.mx.spring.redis.enums;

/**
 * 分布式锁类型
 *
 * @Author: mengxiang.
 * @Date 2026/07/06.
 */
public enum LockType {

    /**
     * 分布式锁
     */
    DISTRIBUTED("分布式锁"),

    /**
     * 公平锁
     */
    FAIR("公平锁"),

    /**
     * 读锁
     */
    READ("读锁"),

    /**
     * 写锁
     */
    WRITE("写锁");

    private final String description;

    LockType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
