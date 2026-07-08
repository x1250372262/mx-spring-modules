package com.ceshi.app;

import cn.dev33.satoken.stp.SaTokenInfo;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.handler.ILoginHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class DefaultLoginHandler implements ILoginHandler {

    @Override
    public SecurityUser loginBefore(Map<String, String> params) throws MxException {
        log.info("登录前处理");
        return null;
    }

    @Override
    public Map<String, Object> loginSuccess(Map<String, String> params, SecurityUser securityUser) throws MxException {
        log.info("登录成功处理");
        return null;
    }

    @Override
    public void loginFail(Map<String, String> params, SecurityUser securityUser) throws MxException {
    }

    @Override
    public void loginComplete(Map<String, String> params, SecurityUser securityUser, SaTokenInfo saTokenInfo) throws MxException {
    }

    @Override
    public void logoutBefore(Map<String, String> params, String loginId) throws MxException {
    }

    @Override
    public void logoutAfter(Map<String, String> params, String loginId) throws MxException {
    }

    @Override
    public void checkLoginCustom(SecurityUser securityUser) throws MxException {
    }
}
