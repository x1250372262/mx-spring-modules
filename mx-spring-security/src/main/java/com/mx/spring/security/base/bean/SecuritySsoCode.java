package com.mx.spring.security.base.bean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * SSO 标识（存在缓存中，由公司端页面换取登录结果）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecuritySsoCode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标识
     */
    private String code;

    /**
     * 来源客户端（如 manager）
     */
    private String fromClient;

    /**
     * 来源登录用户id（用于审计回溯）
     */
    private String fromLoginId;

    /**
     * 目标客户端（即公司端自己的 client）
     */
    private String targetClient;

    /**
     * 目标资源id（公司id）
     */
    private String resourceId;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 过期时间（毫秒时间戳）
     */
    private Long expire;
}
