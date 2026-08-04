package com.mx.spring.security.base.exception;

import com.mx.spring.dev.exception.MxException;

/**
 * 未修改默认密码异常
 *
 * @author mengxiang
 */
public class MxNoUpdateDefaultPasswordException extends MxException {

    public MxNoUpdateDefaultPasswordException(String message) {
        super(message);
    }
}
