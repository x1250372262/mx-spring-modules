package com.mx.spring.security.handler.impl;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.handler.IUserHandler;
import java.util.Map;

public class DefaultUserHandler implements IUserHandler {

    @Override
    public void createBefore(Map<String, String> params) throws MxException {
    }

    @Override
    public void createAfter(Map<String, String> params, SecurityUser securityUser) throws MxException {
    }
}
