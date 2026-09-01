package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;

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
    MxResult generateQrcode();

    /**
     * 检查二维码状态
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    MxResult checkQrcode(String loginKey);

    /**
     * 扫码方法
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    MxResult scan(String loginKey);

    /**
     * 登录
     *
     * @param loginId
     * @param loginKey
     * @return
     * @throws Exception
     */
    MxResult login(String loginId, String loginKey);

    /**
     * 扫码之后取消登录
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    MxResult cancelLogin(String loginKey);
}
