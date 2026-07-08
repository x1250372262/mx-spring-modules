package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.bean.LoginResult;
import com.mx.spring.security.base.bean.SecurityLoginInfoBean;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.base.vo.SecurityLoginVO;
import com.mx.spring.security.base.vo.SecurityUserVO;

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
    LoginResult login(String userName, String password);

    /**
     * 扫码登录
     *
     * @param securityUser
     * @return
     * @throws Exception
     */
    LoginResult scanLogin(SecurityUser securityUser);


    /**
     * 退出登录
     *
     * @return
     * @throws Exception
     */
    void logout();


    /**
     * 获取登录人信息
     *
     * @return
     * @throws Exception
     */
    SecurityLoginVO info();

    /**
     * 修改登录人信息
     *
     * @param securityLoginInfoBean
     * @return
     * @throws Exception
     */
    SecurityUserVO update(SecurityLoginInfoBean securityLoginInfoBean);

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
    void password(String oldPassword, String newPassword, String rePassword, String mode);

    /**
     * 解锁
     *
     * @param id
     * @param password
     * @return
     * @throws Exception
     */
    void unlock(String id, String password);

    /**
     * 锁定
     *
     * @param id
     * @return
     * @throws Exception
     */
    void lock(String id);

    /**
     * 检查是否加锁
     *
     * @param id
     * @return
     * @throws Exception
     */
    void checkLock(String id);
}
