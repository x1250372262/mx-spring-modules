package com.mx.spring.security.web.service;

import com.mx.spring.dev.result.MxResult;

/**
 * SSO 服务：管理端免密进入公司端指定资源。
 * <p>
 * 三个接口分别部署在不同端：管理端部署只用 {@link #request}，公司端部署只用 {@link #code} 和 {@link #exchange}。
 */
public interface ISecuritySsoService {

    /**
     * 管理端调用：申请 SSO 标识（内部调用公司端接口）。需管理端已登录。
     *
     * @param resourceId 目标资源id（公司id）
     * @return 公司端返回的 {code, pageUrl}
     */
    MxResult request(String resourceId);

    /**
     * 公司端调用：校验密钥与来源后生成标识，存入缓存。
     *
     * @param resourceId  目标资源id（公司id）
     * @param fromClient  来源客户端
     * @param fromLoginId 来源登录用户id
     * @param secret      共享密钥（请求头 X-Sso-Secret）
     * @return {code, pageUrl}
     */
    MxResult code(String resourceId, String fromClient, String fromLoginId, String secret);

    /**
     * 公司端调用：用标识换取登录结果（标识一次性消费）。
     *
     * @param code 标识
     * @return 与普通登录一致的 LoginResult
     */
    MxResult exchange(String code);
}
