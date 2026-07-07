package com.ceshi.app;

import cn.dev33.satoken.stp.SaTokenInfo;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.handler.ILoginHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class DefaultLoginHandler implements ILoginHandler {

    @Override
    public MxResult loginBefore(Map<String, String> params) throws MxException {
        log.info("登录前处理");
        return MxResult.ok();
    }

    @Override
    public MxResult loginSuccess(Map<String, String> params, SecurityUser securityUser) throws MxException {
        log.info("登录成功处理");
        return MxResult.ok();
    }

    @Override
    public MxResult loginFail(Map<String, String> params, SecurityUser securityUser) throws MxException {
        return MxResult.ok();
    }

    @Override
    public void loginComplete(Map<String, String> params, SecurityUser securityUser, SaTokenInfo saTokenInfo) throws MxException {
    }

    @Override
    public MxResult logoutBefore(Map<String, String> params, String loginId) throws MxException {
        return MxResult.ok();
    }

    @Override
    public MxResult logoutAfter(Map<String, String> params, String loginId) throws MxException {
        return MxResult.ok();
    }

    @Override
    public void checkLoginCustom(SecurityUser securityUser) throws MxException {
    }
}
