package com.mx.spring.dev.exception;

import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.code.ICode;
import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class MxException extends RuntimeException {

    protected final String code;

    public MxException(String message) {
        super(message);
        this.code = Code.ERROR.code();
    }

    public MxException(String message, Throwable e) {
        super(message, e);
        this.code = Code.ERROR.code();
    }

    public MxException(ICode code) {
        super(code.msg());
        this.code = code.code();
    }

    public MxException(ICode code, String message) {
        super(message);
        this.code = code.code();
    }

    public MxException(ICode code, String message, Throwable e) {
        super(message, e);
        this.code = code.code();
    }

}
