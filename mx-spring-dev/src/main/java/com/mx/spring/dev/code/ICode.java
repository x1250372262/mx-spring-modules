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
     *
     * @return
     */
    String code();

    /**
     * 错误信息
     *
     * @return
     */
    String msg();

    /**
     * i18nKey
     *
     * @return
     */
    default String i18nKey() {
        return "";
    }
}
