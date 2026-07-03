package com.mx.spring.security.base.exception;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public class MxNoUpdateDefaultPasswordException extends RuntimeException {

    public MxNoUpdateDefaultPasswordException(String message) {
        super(message);
    }
}
