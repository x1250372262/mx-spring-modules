package com.mx.spring.captcha.sms;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 短信验证码缓存对象
 */
@Data
@AllArgsConstructor
public class SmsBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String code;
    private String mobile;
    /**
     * 过期时间戳（毫秒）
     */
    private long expire;
}
