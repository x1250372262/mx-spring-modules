package com.mx.spring.security.base.exception;

import com.mx.spring.dev.exception.MxException;

/**
 * 锁定异常
 *
 * @author mengxiang
 */
public class MxLockException extends MxException {

    public MxLockException(String message) {
        super(message);
    }
}
