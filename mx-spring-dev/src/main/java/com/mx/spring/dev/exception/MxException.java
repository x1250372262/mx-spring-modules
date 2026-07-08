package com.mx.spring.dev.exception;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.code.ICode;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class MxException extends RuntimeException {

    private final String code;

    private final String i18nKey;

    private boolean i18nFlag = true;



    public MxException(String message) {
        super(message);
        this.code = Code.ERROR.code();
        this.i18nKey = Code.ERROR.i18nKey();
    }

    public MxException(String message, Throwable e) {
        super(message, e);
        this.code = Code.ERROR.code();
        this.i18nKey = Code.ERROR.i18nKey();
    }

    public MxException(ICode code) {
        super(code.msg());
        this.code = code.code();
        this.i18nKey = code.i18nKey();
    }

    public MxException(ICode code, String message) {
        super(message);
        this.code = code.code();
        this.i18nKey = code.i18nKey();
    }

    public MxException(ICode code, String message,boolean is18n) {
        super(message);
        this.code = code.code();
        this.i18nKey = code.i18nKey();
        this.i18nFlag = is18n;
    }

    public MxException(ICode code, String message, Throwable e) {
        super(message, e);
        this.code = code.code();
        this.i18nKey = code.i18nKey();
    }


}
