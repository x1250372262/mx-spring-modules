package com.mx.spring.security.handler.impl;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.handler.IUserHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DefaultUserHandler implements IUserHandler {

    @Override
    public MxResult createBefore(Map<String, String> params) throws MxException {
        return MxResult.ok();
    }

    @Override
    public MxResult createAfter(Map<String, String> params, SecurityUser securityUser) throws MxException {
        return MxResult.ok();
    }
}
