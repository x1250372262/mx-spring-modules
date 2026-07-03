package com.mx.spring.security.handler;

import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.code.SecurityCode;

/**
 * Handler 工具方法
 */
public class Handler {

    public static boolean error(MxResult result) {
        return result == null || SecurityCode.SECURITY_CHECK_ERROR.code().equals(result.code());
    }
}
