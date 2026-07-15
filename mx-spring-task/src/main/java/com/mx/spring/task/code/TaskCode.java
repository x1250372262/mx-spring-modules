package com.mx.spring.task.code;

import com.mx.spring.dev.code.ICode;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 短信错误码
 */
public enum TaskCode implements ICode {

    /**
     * 任务错误码
     */
    TASK_NOT_EXIT("TASK00", "MX.CODE.TASK.TASK_NOT_EXIT", "任务不存在");


    private final String code;
    private final String i18nKey;
    private final String msg;

    TaskCode(String code, String i18nKey, String msg) {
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
