package com.mx.spring.face.exception;

import com.mx.spring.dev.code.ICode;
import com.mx.spring.dev.exception.MxException;

/**
 * 人脸识别异常
 *
 * @author mengxiang
 */
public class FaceException extends MxException {

    public FaceException(ICode code) {
        super(code);
    }

    public FaceException(ICode code, String message) {
        super(code, message);
    }

    public FaceException(ICode code, String message, Throwable e) {
        super(code, message, e);
    }
}
