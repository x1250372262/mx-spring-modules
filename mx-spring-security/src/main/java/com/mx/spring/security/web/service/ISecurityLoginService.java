package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.bean.SecurityLoginInfoBean;
import com.mx.spring.security.base.model.SecurityUser;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public interface ISecurityLoginService {

    /**
     * 登录
     *
     * @param userName
     * @param password
     * @return
     * @throws Exception
     */
    MxResult login(String userName, String password);

    /**
     * 通用登录
     *
     * @param securityUser
     * @return
     * @throws Exception
     */
    MxResult commonLogin(SecurityUser securityUser);


    /**
     * 退出登录
     *
     * @return
     * @throws Exception
     */
    MxResult logout();


    /**
     * 获取登录人信息
     *
     * @return
     * @throws Exception
     */
    MxResult info();

    /**
     * 修改登录人信息
     *
     * @param securityLoginInfoBean
     * @return
     * @throws Exception
     */
    MxResult update(SecurityLoginInfoBean securityLoginInfoBean);

    /**
     * 修改密码
     *
     * @param oldPassword
     * @param newPassword
     * @param rePassword
     * @param mode
     * @return
     * @throws Exception
     */
    MxResult password(String oldPassword, String newPassword, String rePassword, String mode);

    /**
     * 解锁
     *
     * @param id
     * @param password
     * @return
     * @throws Exception
     */
    MxResult unlock(String id, String password);

    /**
     * 锁定
     *
     * @param id
     * @return
     * @throws Exception
     */
    MxResult lock(String id);

    /**
     * 检查是否加锁
     *
     * @param id
     * @return
     * @throws Exception
     */
    MxResult checkLock(String id);
}
