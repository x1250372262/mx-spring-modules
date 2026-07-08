package com.mx.spring.upload.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 显示url枚举
 */
@Getter
public enum ShowUrlTypeEnum {

    /**
     * 静态
     */
    STATICS("statics"),

    /**
     * 动态
     */
    DYNAMIC("dynamic");

    private final String value;

    ShowUrlTypeEnum(String value) {
        this.value = value;
    }

    public static ShowUrlTypeEnum fromValue(String value) {
        for (ShowUrlTypeEnum e : values()) {
            if (Objects.equals(e.value, value)) {
                return e;
            }
        }
        return STATICS;
    }
}
