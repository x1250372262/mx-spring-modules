package com.mx.spring.mqtt.enums;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: qos枚举
 */

@Getter
public enum QosEnum {

    QOS_AT_MOST_ONCE(0),
    QOS_AT_LEAST_ONCE(1),
    QOS_EXACTLY_ONCE(2);

    private final int value;

    QosEnum(int value) {
        this.value = value;
    }

}
