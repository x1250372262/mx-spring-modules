package com.mx.spring.security.web.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.util.DateUtil;
import com.mx.spring.dev.util.WebUtil;
import com.mx.spring.security.adapter.AbstractScanLoginCacheStoreAdapter;
import com.mx.spring.security.base.bean.ScanQrcode;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.ScanQrcodeEnum;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.handler.Handler;
import com.mx.spring.security.handler.ILoginHandler;
import com.mx.spring.security.web.mapper.ISecurityUserMapper;
import com.mx.spring.security.web.service.ISecurityLoginService;
import com.mx.spring.security.web.service.ISecurityScanLoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

import static com.mx.spring.security.base.code.SecurityCode.*;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityScanLoginServiceImpl implements ISecurityScanLoginService {

    private final MxSecurityConfig config;
    private final ISecurityLoginService iSecurityLoginService;
    private final ISecurityUserMapper iSecurityUserMapper;
    private final AbstractScanLoginCacheStoreAdapter scanLoginCacheStoreAdapter;
    private final ILoginHandler iLoginHandler;


    @Override
    public MxResult generateQrcode() throws Exception {
        int qrCodeExpires = config.getScanLogin().getQrCodeExpire();
        if (qrCodeExpires <= 0) {
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_EXPIRES_ERROR);
        }
        //生成二维码key
        String loginKey = scanLoginCacheStoreAdapter.createLoginKey();
        //保存redis 设置过期时间 可以配置文件配置
        long expire = System.currentTimeMillis() + DateUtil.SECOND * qrCodeExpires;
        ScanQrcode scanQrcode = new ScanQrcode(loginKey, expire, ScanQrcodeEnum.WAIT);
        String qrcodeKey = scanLoginCacheStoreAdapter.createStoreKey(loginKey);
        scanLoginCacheStoreAdapter.cacheScanQrcode(qrcodeKey, scanQrcode);

        return MxResult.okData(scanQrcode).attr("qrcode","");
    }

    @Override
    public MxResult checkQrcode(String loginKey) throws Exception {
        String qrcodeKey = scanLoginCacheStoreAdapter.createStoreKey(loginKey);
        ScanQrcode scanQrcode = scanLoginCacheStoreAdapter.getScanQrcode(qrcodeKey);
        if (scanQrcode == null) {
            scanLoginCacheStoreAdapter.deleteScanQrcode(qrcodeKey);
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_TIMEOUT);
        }
        //过期
        if (scanQrcode.getExpire() <= System.currentTimeMillis()) {
            scanLoginCacheStoreAdapter.deleteScanQrcode(qrcodeKey);
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_TIMEOUT);
        }
        return MxResult.okData(scanQrcode.getScanQrcodeEnum().name())
                .attr("loginResult",scanQrcode.getLoginResult());
    }

    @Override
    public MxResult scan(String loginKey) throws Exception {
        String qrcodeKey = scanLoginCacheStoreAdapter.createStoreKey(loginKey);
        ScanQrcode scanQrcode = scanLoginCacheStoreAdapter.getScanQrcode(qrcodeKey);
        if (scanQrcode == null) {
            scanLoginCacheStoreAdapter.deleteScanQrcode(qrcodeKey);
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_TIMEOUT);
        }
        //过期
        if (scanQrcode.getExpire() <= System.currentTimeMillis()) {
            scanLoginCacheStoreAdapter.deleteScanQrcode(qrcodeKey);
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_TIMEOUT);
        }
        //已经扫过码了
        if (ScanQrcodeEnum.WAIT != scanQrcode.getScanQrcodeEnum()) {
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_REPEAT);
        }
        scanQrcode.setScanQrcodeEnum(ScanQrcodeEnum.SCAN);
        scanLoginCacheStoreAdapter.cacheScanQrcode(qrcodeKey, scanQrcode);
        return MxResult.ok();
    }

    @Override
    public MxResult login(String loginId, String loginKey) throws Exception {
        String qrcodeKey = scanLoginCacheStoreAdapter.createStoreKey(loginKey);
        ScanQrcode scanQrcode = scanLoginCacheStoreAdapter.getScanQrcode(qrcodeKey);
        if (scanQrcode == null) {
            scanLoginCacheStoreAdapter.deleteScanQrcode(qrcodeKey);
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_TIMEOUT);
        }
        //过期
        if (scanQrcode.getExpire() <= System.currentTimeMillis()) {
            scanLoginCacheStoreAdapter.deleteScanQrcode(qrcodeKey);
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_TIMEOUT);
        }
        //没有扫码
        if (ScanQrcodeEnum.SCAN != scanQrcode.getScanQrcodeEnum()) {
            return MxResult.create(SECURITY_LOGIN_SCAN_QRCODE_NEED_SCAN);
        }
        Map<String, String> params = JakartaServletUtil.getParamMap(WebUtil.getRequest());
        MxResult r = iLoginHandler.loginBefore(params);
        if(Handler.error(r)){
            return r;
        }
        SecurityUser securityUser = r.attr("securityUser");
        if (securityUser == null) {
            securityUser = iSecurityUserMapper.selectById(loginId);
        }
        if (securityUser == null) {
            return MxResult.create(SECURITY_LOGIN_USER_NOT_EXIST);
        }
        if (Objects.equals(Constants.BOOL_TRUE, securityUser.getDisableStatus())) {
            return MxResult.create(SECURITY_LOGIN_USER_DISABLE);
        }
        //锁住了
        if (Objects.equals(Constants.BOOL_TRUE, securityUser.getLoginLockStatus()) && System.currentTimeMillis() < securityUser.getLoginLockEndTime()) {
            String msg = SECURITY_LOGIN_USER_LOCKED.msg();
            msg = StrUtil.format(msg, DateUtil.formatTime(securityUser.getLoginLockEndTime(), DateUtil.YYYY_MM_DD_HH_MM_SS));
            return MxResult.create(SECURITY_LOGIN_USER_LOCKED.code()).msg(msg);
        } else if (Objects.equals(Constants.BOOL_TRUE, securityUser.getLoginLockStatus()) && System.currentTimeMillis() > securityUser.getLoginLockEndTime()) {
            securityUser.setLoginLockStatus(Constants.BOOL_FALSE);
            securityUser.setLoginErrorCount(0);
            securityUser.setLoginLockStartTime(0L);
            securityUser.setLoginLockEndTime(0L);
        }
        MxResult mxResult = iSecurityLoginService.scanLogin(securityUser);
        if (mxResult.isSuccess()) {
            scanQrcode.setScanQrcodeEnum(ScanQrcodeEnum.LOGIN_SUCCESS);
            scanQrcode.setLoginResult(mxResult.data());
        } else {
            scanQrcode.setScanQrcodeEnum(ScanQrcodeEnum.LOGIN_FAIL);
        }
        scanLoginCacheStoreAdapter.cacheScanQrcode(qrcodeKey,scanQrcode);
        return mxResult;
    }

    @Override
    public MxResult cancelLogin(String loginKey) throws Exception {
        String qrcodeKey = scanLoginCacheStoreAdapter.createStoreKey(loginKey);
        ScanQrcode scanQrcode = scanLoginCacheStoreAdapter.getScanQrcode(qrcodeKey);
        if (scanQrcode != null) {
            scanLoginCacheStoreAdapter.deleteScanQrcode(qrcodeKey);
        }
        return MxResult.ok();
    }

}
