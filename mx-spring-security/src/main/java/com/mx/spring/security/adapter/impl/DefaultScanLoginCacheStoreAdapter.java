package com.mx.spring.security.adapter.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mx.spring.security.adapter.AbstractScanLoginCacheStoreAdapter;
import com.mx.spring.security.base.bean.ScanQrcode;

import java.util.concurrent.TimeUnit;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 本地 Caffeine 缓存实现的扫码登录存储适配器
 */
public class DefaultScanLoginCacheStoreAdapter extends AbstractScanLoginCacheStoreAdapter {

    private final Cache<String, ScanQrcode> dataMap;

    public DefaultScanLoginCacheStoreAdapter(int scanLoginQrCodeExpire) {
        this.dataMap = Caffeine.newBuilder()
                .expireAfterWrite(scanLoginQrCodeExpire, TimeUnit.SECONDS)
                .build();
    }

    @Override
    public void cacheScanQrcode(String qrcodeKey, ScanQrcode scanQrcode) {
        dataMap.put(qrcodeKey, scanQrcode);
    }

    @Override
    public ScanQrcode getScanQrcode(String qrcodeKey) {
        return dataMap.getIfPresent(qrcodeKey);
    }

    @Override
    public void deleteScanQrcode(String qrcodeKey) {
        dataMap.invalidate(qrcodeKey);
    }

    @Override
    public void clearCache(long time) {
        dataMap.cleanUp();
    }
}
