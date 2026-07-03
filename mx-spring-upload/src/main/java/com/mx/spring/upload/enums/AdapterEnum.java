package com.mx.spring.upload.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 适配器枚举
 */
@Getter
public enum AdapterEnum {

    LOCAL("local"),
    MINIO("minio"),
    QI_NIU("qiniu"),
    TX("tx"),
    ALI("ali"),
    OTHER("other");

    private final String value;

    AdapterEnum(String value) { this.value = value; }

    public static AdapterEnum fromValue(String value) {
        for (AdapterEnum e : values()) {
            if (Objects.equals(e.value, value)) return e;
        }
        return OTHER;
    }
}
