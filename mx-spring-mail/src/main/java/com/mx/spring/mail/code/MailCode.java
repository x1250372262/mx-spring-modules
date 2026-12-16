package com.mx.spring.mail.code;

import com.mx.spring.dev.code.ICode;

/**
 * 邮件模块错误码：发送前的本地校验与失败场景。
 *
 * @author mengxiang
 */
public enum MailCode implements ICode {

    /**
     * 邮件参数为空
     */
    PARAM_EMPTY("ML0001", "MX.CODE.MAIL.PARAM_EMPTY", "邮件参数为空"),
    /**
     * 未指定收件人
     */
    NO_RECIPIENT("ML0002", "MX.CODE.MAIL.NO_RECIPIENT", "未指定收件人"),
    /**
     * 邮件服务不可用（未配置 spring.mail.host）
     */
    SENDER_UNAVAILABLE("ML0003", "MX.CODE.MAIL.SENDER_UNAVAILABLE", "邮件服务未配置"),
    /**
     * 未配置发件人
     */
    FROM_EMPTY("ML0004", "MX.CODE.MAIL.FROM_EMPTY", "未配置发件人"),
    /**
     * 邮件发送失败（底层异常）
     */
    SEND_ERROR("ML0005", "MX.CODE.MAIL.SEND_ERROR", "邮件发送失败");

    private final String code;
    private final String i18nKey;
    private final String msg;

    MailCode(String code, String i18nKey, String msg) {
        this.code = code;
        this.i18nKey = i18nKey;
        this.msg = msg;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String i18nKey() {
        return i18nKey;
    }

    @Override
    public String msg() {
        return msg;
    }
}
