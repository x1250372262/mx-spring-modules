package com.mx.spring.security.web.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.annotation.NoLogin;
import com.mx.spring.security.web.service.ISecuritySsoService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import static com.mx.spring.security.base.constant.SecurityConstants.SSO_SECRET_HEADER;

/**
 * SSO 接口。
 * <p>
 * 管理端与公司端是同一份代码的不同部署，三个接口按端使用：
 * 管理端部署用 {@code /request}，公司端部署用 {@code /code} 与 {@code /exchange}。
 */
@MxRestController
@RequestMapping("/sso")
@RequiredArgsConstructor
public class SecuritySsoController {

    private final ISecuritySsoService iSecuritySsoService;

    /**
     * 管理端：申请 SSO 标识（需管理端已登录），内部调用公司端接口
     */
    @PostMapping("/request")
    public MxResult request(@NotBlank(message = "resourceId不能为空") String resourceId) {
        return iSecuritySsoService.request(resourceId);
    }

    /**
     * 公司端：服务端之间调用，校验密钥与来源后生成标识
     */
    @PostMapping("/code")
    @NoLogin
    public MxResult code(@NotBlank(message = "resourceId不能为空") String resourceId,
                         String fromClient,
                         String fromLoginId,
                         @RequestHeader(value = SSO_SECRET_HEADER, required = false) String secret) {
        return iSecuritySsoService.code(resourceId, fromClient, fromLoginId, secret);
    }

    /**
     * 公司端：SSO 页面用标识换取登录结果
     */
    @PostMapping("/exchange")
    @NoLogin
    public MxResult exchange(@NotBlank(message = "code不能为空") String code) {
        return iSecuritySsoService.exchange(code);
    }
}
