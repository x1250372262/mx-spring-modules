package com.mx.spring.dev.code;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 错误码接口
 */
public interface ICode {

    /**
     * 错误码
     */
    String code();

    /**
     * 错误信息
     */
    String msg();

    /**
     * i18nKey
     *
     */
    default String i18nKey() {
        return "";
    }
}
