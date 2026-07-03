package com.mx.spring.security.handler.impl;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.security.base.enums.ResourceType;
import com.mx.spring.security.handler.IResourceHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DefaultResourceHandler implements IResourceHandler {

    @Override
    public String buildResourceId(ResourceType resourceType, String loginId) throws MxException {
        return null;
    }

    @Override
    public String buildResourceIdNoLogin(ResourceType resourceType, Map<String, String> params) throws MxException {
        return null;
    }
}
