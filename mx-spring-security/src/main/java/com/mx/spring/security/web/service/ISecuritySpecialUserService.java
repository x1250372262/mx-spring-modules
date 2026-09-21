package com.mx.spring.security.web.service;

import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.model.SecurityUser;

/**
 * 特殊账号服务。
 * <p>
 * 每个 resourceId 一个，供管理端 SSO 进入公司端时承接会话，权限与总管理员一致。
 * 由业务在创建公司时调用创建，不做懒创建。
 *
 * @author xujianpeng
 */
public interface ISecuritySpecialUserService {


    /**
     * 创建特殊账号
     *
     * @param resourceId 资源id（公司id）
     * @param userName   用户名，为空则自动生成
     * @param realName   显示名，为空则用默认值
     * @return 账号id
     */
    MxResult create(String resourceId, String userName, String realName);

    /**
     * 查询特殊账号
     *
     * @param resourceId 资源id（公司id）
     * @return 不存在返回 null
     */
    SecurityUser get(String resourceId);

    /**
     * 删除特殊账号（公司删除时调用）
     *
     * @param resourceId 资源id（公司id）
     * @return 是否删除成功
     */
    MxResult delete(String resourceId);
}
