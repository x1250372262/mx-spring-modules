package com.mx.spring.security.base.bean;

import com.mx.spring.security.base.enums.ScanQrcodeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 扫码登录二维码信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScanQrcode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 登录标识
     */
    private String loginKey;

    /**
     * 过期时间戳（毫秒）
     */
    private long expire;

    /**
     * 二维码状态
     */
    private ScanQrcodeEnum scanQrcodeEnum;

    /**
     * 登录结果
     */
    private LoginResult loginResult;

    public ScanQrcode(String loginKey, long expire, ScanQrcodeEnum scanQrcodeEnum) {
        this.loginKey = loginKey;
        this.expire = expire;
        this.scanQrcodeEnum = scanQrcodeEnum;
    }
}
