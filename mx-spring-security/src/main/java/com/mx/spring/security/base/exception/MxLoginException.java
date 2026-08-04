package com.mx.spring.security.base.exception;

import com.mx.spring.dev.exception.MxException;

/**
 * 登录异常
 *
 * @author mengxiang
 */
public class MxLoginException extends MxException {

    public MxLoginException(String message) {
        super(message);
    }
}
