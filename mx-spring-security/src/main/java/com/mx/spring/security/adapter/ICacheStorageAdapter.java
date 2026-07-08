package com.mx.spring.security.adapter;


import com.mx.spring.security.base.bean.LoginUser;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 缓存接口
 */
public interface ICacheStorageAdapter {

    /**
     * 缓存用户
     *
     * @param userKey
     * @param loginUser
     * @throws Exception
     */
    void cacheUser(String userKey, LoginUser loginUser);

    /**
     * 获取用户
     *
     * @param userKey
     * @return
     * @throws Exception
     */
    LoginUser getUser(String userKey);

    /**
     * 清空用户缓存
     *
     * @param userKey
     * @throws Exception
     */
    void clearUser(String userKey);

    /**
     * 锁定
     *
     * @param lockKey
     * @param loginId
     * @throws Exception
     */
    void lock(String lockKey, String loginId);

    /**
     * 解锁
     *
     * @param lockKey
     * @throws Exception
     */
    void unlock(String lockKey);

    /**
     * 检查锁定状态
     *
     * @param lockKey
     * @return
     * @throws Exception
     */
    boolean checkLock(String lockKey);

    /**
     * 设置修改密码key
     *
     * @param defaultPasswordKey
     * @param loginId
     * @throws Exception
     */
    void setDefaultPasswordKey(String defaultPasswordKey, String loginId);

    /**
     * 删除修改密码key
     *
     * @param defaultPasswordKey
     * @throws Exception
     */
    void removeDefaultPasswordKey(String defaultPasswordKey);

    /**
     * 检查是否修改默认登录秒没
     *
     * @param defaultPasswordKey
     * @return
     * @throws Exception
     */
    boolean checkDefaultPassword(String defaultPasswordKey);

    /**
     * 权限列表
     *
     * @param permissionKey
     * @return
     * @throws Exception
     */
    List<String> permissionList(String permissionKey);

    /**
     * 缓存权限
     *
     * @param permissionKey
     * @param permissionList
     * @throws Exception
     */
    void cachePermission(String permissionKey, List<String> permissionList);

    /**
     * 清空缓存权限
     *
     * @param permissionKey
     * @throws Exception
     */
    void clearPermission(String permissionKey);
}