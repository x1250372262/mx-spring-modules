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

    /**
     * 本地
     */
    LOCAL("local"),

    /**
     * minio
     */
    MINIO("minio"),

    /**
     * 七牛云
     */
    QI_NIU("qiniu"),

    /**
     * 腾讯
     */
    TX("tx"),

    /**
     * 阿里
     */
    ALI("ali"),

    /**
     * 其他的
     */
    OTHER("other");

    private final String value;

    AdapterEnum(String value) {
        this.value = value;
    }

    public static AdapterEnum fromValue(String value) {
        for (AdapterEnum e : values()) {
            if (Objects.equals(e.value, value)) {
                return e;
            }
        }
        return OTHER;
    }
}
