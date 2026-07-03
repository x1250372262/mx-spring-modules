package com.mx.spring.security.handler;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.security.base.enums.ResourceType;

import java.util.Map;

/**
 * 资源处理器接口，用于构建 resourceId。
 */
public interface IResourceHandler {

    /**
     * 根据登录用户构建 resourceId
     *
     * @param resourceType 资源类型
     * @param loginId      登录用户ID
     * @return resourceId
     */
    String buildResourceId(ResourceType resourceType, String loginId) throws MxException;

    /**
     * 无需登录时根据请求参数构建 resourceId
     *
     * @param resourceType 资源类型
     * @param params       请求参数
     * @return resourceId
     */
    String buildResourceIdNoLogin(ResourceType resourceType, Map<String, String> params) throws MxException;
}
