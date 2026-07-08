package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.bean.ScanQrcode;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public interface ISecurityScanLoginService {


    /**
     * 生成登录二维码
     *
     * @return
     * @throws Exception
     */
    ScanQrcode generateQrcode();

    /**
     * 检查二维码状态
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    ScanQrcode checkQrcode(String loginKey);

    /**
     * 扫码方法
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    void scan(String loginKey);

    /**
     * 登录
     *
     * @param loginId
     * @param loginKey
     * @return
     * @throws Exception
     */
    void login(String loginId, String loginKey);

    /**
     * 扫码之后取消登录
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    void cancelLogin(String loginKey);
}
