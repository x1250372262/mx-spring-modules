package com.mx.spring.security.adapter;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.security.base.bean.ScanQrcode;

import java.util.UUID;

import static com.mx.spring.security.base.constant.SecurityConstants.QRCODE_KEY;


/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 扫码登录缓存存储抽象适配器
 */
public abstract class AbstractScanLoginCacheStoreAdapter {

    /**
     * 创建登录key
     */
    public String createLoginKey() {
        return "SCAN_LOGIN-" + UUID.randomUUID();
    }

    /**
     * 创建存储key
     */
    public String createStoreKey(String loginKey) {
        return StrUtil.format(QRCODE_KEY, loginKey);
    }

    /**
     * 缓存二维码信息
     *
     * @param qrcodeKey
     * @param scanQrcode
     */
    public abstract void cacheScanQrcode(String qrcodeKey, ScanQrcode scanQrcode);

    /**
     * 获取二维码信息
     *
     * @param qrcodeKey
     * @return
     */
    public abstract ScanQrcode getScanQrcode(String qrcodeKey);

    /**
     * 删除二维码信息
     *
     * @param qrcodeKey
     */
    public abstract void deleteScanQrcode(String qrcodeKey);

    /**
     * 清理过期缓存
     *
     * @param time
     */
    public abstract void clearCache(long time);
}
