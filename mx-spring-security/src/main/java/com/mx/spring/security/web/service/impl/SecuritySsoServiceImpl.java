package com.mx.spring.security.web.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.exception.MxExceptionUtil;
import com.mx.spring.dev.result.MxRestClient;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.adapter.ICacheStorageAdapter;
import com.mx.spring.security.base.bean.SecuritySsoCode;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.base.vo.SecuritySsoVO;
import com.mx.spring.security.web.service.ISecurityLoginService;
import com.mx.spring.security.web.service.ISecuritySpecialUserService;
import com.mx.spring.security.web.service.ISecuritySsoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.mx.spring.security.base.code.SecurityCode.*;
import static com.mx.spring.security.base.constant.SecurityConstants.SSO_CODE_PATH;
import static com.mx.spring.security.base.constant.SecurityConstants.SSO_CODE_KEY;
import static com.mx.spring.security.base.constant.SecurityConstants.SSO_SECRET_HEADER;

/**
 * SSO 服务实现。
 * <p>
 * 标识只存放在公司端缓存里，由公司端页面一次性消费，token 不经过地址栏。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecuritySsoServiceImpl implements ISecuritySsoService {

    private final MxSecurityConfig config;

    private final SaUtil saUtil;

    private final ICacheStorageAdapter cacheStorageAdapter;

    private final ISecuritySpecialUserService iSecuritySpecialUserService;

    private final ISecurityLoginService iSecurityLoginService;

    private final MxRestClient mxRestClient;

    @Override
    public MxResult request(String resourceId) {
        MxSecurityConfig.Sso sso = checkEnabled();
        if (StringUtils.isBlank(sso.getTargetUrl())) {
            throw MxExceptionUtil.error("未配置 mx.security.sso.target-url");
        }
        Map<String, String> headers = new HashMap<>(1);
        headers.put(SSO_SECRET_HEADER, StringUtils.defaultString(sso.getSecret()));
        Map<String, Object> params = new HashMap<>(3);
        params.put("resourceId", resourceId);
        params.put("fromClient", config.getClient());
        params.put("fromLoginId", saUtil.loginId());
        String url = StrUtil.removeSuffix(sso.getTargetUrl(), "/") + SSO_CODE_PATH;
        log.info("SSO申请标识: url={} resourceId={} fromLoginId={}", url, resourceId, params.get("fromLoginId"));
        MxResult result = mxRestClient.post(url, headers, params);
        if (result == null) {
            log.error("SSO申请标识失败: 无响应");
            throw MxExceptionUtil.create(SECURITY_SSO_REQUEST_ERROR);
        }
        if (!result.isSuccess()) {
            log.error("SSO申请标识失败: {}", result.toJson());
            //透传公司端的失败原因，便于排障
            throw MxExceptionUtil.create(SECURITY_SSO_REQUEST_ERROR,
                    StringUtils.defaultIfBlank(result.msg(), SECURITY_SSO_REQUEST_ERROR.msg()));
        }
        return result;
    }

    @Override
    public MxResult code(String resourceId, String fromClient, String fromLoginId, String secret) {
        MxSecurityConfig.Sso sso = checkEnabled();
        checkSecret(secret, sso);
        checkTrustedClient(fromClient, sso);
        if (StringUtils.isBlank(resourceId)) {
            throw MxExceptionUtil.error("resourceId不能为空");
        }
        String code = IdUtil.fastSimpleUUID();
        long now = System.currentTimeMillis();
        SecuritySsoCode ssoCode = SecuritySsoCode.builder()
                .code(code)
                .fromClient(fromClient)
                .fromLoginId(fromLoginId)
                .targetClient(config.getClient())
                .resourceId(resourceId)
                .createTime(now)
                .expire(now + sso.getCodeExpire() * 1000)
                .build();
        String cacheKey = StrUtil.format(SSO_CODE_KEY, config.getProject(), code);
        cacheStorageAdapter.set(cacheKey, JSON.toJSONString(ssoCode), sso.getCodeExpire());
        log.info("SSO生成标识: resourceId={} fromClient={} fromLoginId={}", resourceId, fromClient, fromLoginId);
        return MxResult.okData(SecuritySsoVO.builder().code(code).pageUrl(sso.getPageUrl()).build());
    }

    @Override
    public MxResult exchange(String code) {
        checkEnabled();
        if (StringUtils.isBlank(code)) {
            throw MxExceptionUtil.create(SECURITY_SSO_CODE_INVALID);
        }
        String cacheKey = StrUtil.format(SSO_CODE_KEY, config.getProject(), code);
        //一次性消费
        String json = cacheStorageAdapter.getAndDelete(cacheKey);
        if (StringUtils.isBlank(json)) {
            throw MxExceptionUtil.create(SECURITY_SSO_CODE_INVALID);
        }
        SecuritySsoCode ssoCode = JSON.parseObject(json, SecuritySsoCode.class);
        if (ssoCode == null || !Objects.equals(config.getClient(), ssoCode.getTargetClient())) {
            throw MxExceptionUtil.create(SECURITY_SSO_CODE_INVALID);
        }
        //兜底判断过期，避免自定义缓存实现未生效TTL
        if (ssoCode.getExpire() != null && ssoCode.getExpire() <= System.currentTimeMillis()) {
            throw MxExceptionUtil.create(SECURITY_SSO_CODE_INVALID);
        }
        //不做懒创建，没有就是没有
        SecurityUser specialUser = iSecuritySpecialUserService.get(ssoCode.getResourceId());
        if (specialUser == null) {
            throw MxExceptionUtil.create(SECURITY_SSO_SPECIAL_USER_NOT_EXIST);
        }
        if (Objects.equals(Constants.BOOL_TRUE, specialUser.getDisableStatus())) {
            throw MxExceptionUtil.create(SECURITY_LOGIN_USER_DISABLE);
        }
        //复用"已确定用户"的登录流程
        MxResult result = iSecurityLoginService.commonLogin(specialUser);
        if (result.isSuccess()) {
            log.info("SSO登录成功: resourceId={} fromClient={} fromLoginId={} specialUserId={}",
                    ssoCode.getResourceId(), ssoCode.getFromClient(), ssoCode.getFromLoginId(), specialUser.getId());
        } else {
            log.error("SSO登录失败: resourceId={} result={}", ssoCode.getResourceId(), result.toJson());
        }
        return result;
    }

    /**
     * 校验是否启用
     */
    private MxSecurityConfig.Sso checkEnabled() {
        MxSecurityConfig.Sso sso = config.getSso();
        if (sso == null || !sso.isEnabled()) {
            throw MxExceptionUtil.create(SECURITY_SSO_DISABLED);
        }
        return sso;
    }

    /**
     * 校验共享密钥；未配置密钥则跳过（仅建议内网调试使用）
     */
    private void checkSecret(String secret, MxSecurityConfig.Sso sso) {
        if (StringUtils.isBlank(sso.getSecret())) {
            return;
        }
        if (!Objects.equals(sso.getSecret(), secret)) {
            throw MxExceptionUtil.create(SECURITY_SSO_SECRET_ERROR);
        }
    }

    /**
     * 校验来源客户端是否在受信白名单内；未配置则不校验
     */
    private void checkTrustedClient(String fromClient, MxSecurityConfig.Sso sso) {
        if (StringUtils.isBlank(sso.getTrustedClients())) {
            return;
        }
        boolean trusted = Arrays.stream(sso.getTrustedClients().split("\\|"))
                .map(String::trim)
                .anyMatch(client -> Objects.equals(client, fromClient));
        if (!trusted) {
            throw MxExceptionUtil.create(SECURITY_SSO_CLIENT_NOT_TRUSTED);
        }
    }
}
