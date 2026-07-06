package com.mx.spring.security.satoken.listener;

import cn.dev33.satoken.listener.SaTokenListenerForSimple;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.http.useragent.UserAgentUtil;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.dev.support.ip2region.IpRegionBean;
import com.mx.spring.dev.support.ip2region.IpRegionUtil;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.dev.util.IpUtil;
import com.mx.spring.dev.util.WebUtil;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.OperationType;
import com.mx.spring.security.base.model.SecurityOperationLog;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.event.OperationLogEvent;
import com.mx.spring.security.web.controller.SecurityLoginController;
import com.mx.spring.security.web.mapper.ISecurityUserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.tomcat.util.net.IPv6Utils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.mx.spring.security.base.constant.PermissionConstant.*;

@Component
@RequiredArgsConstructor
public class MxSaTokenListener extends SaTokenListenerForSimple {

    private final ApplicationContext applicationContext;
    private final MxSecurityConfig config;
    private final ISecurityUserMapper iSecurityUserMapper;

    private SecurityOperationLog createOperationLog(String title, Map<String, String> logData, String methodName, String loginId) throws MxException {
        SecurityUser securityUser = iSecurityUserMapper.selectById(loginId);
        HttpServletRequest request = WebUtil.getRequest();
        String userAgentStr = request.getHeader("user-agent");
        SecurityOperationLog securityOperationLog = SecurityOperationLog.builder()
                .id(IdUtil.fastSimpleUUID())
                .resourceId(securityUser.getResourceId())
                .title(title)
                .client(config.getClient())
                .type(OperationType.LOGIN.name())
                .typeName(I18nHelper.getMsg(OperationType.LOGIN.i18nKey(), OperationType.LOGIN.value()))
                .userId(Convert.toStr(loginId))
                .userName(StringUtils.defaultIfBlank(securityUser.getRealName(), securityUser.getUserName()))
                .createTime(System.currentTimeMillis())
                .requestUrl(request.getRequestURI())
                .requestParam(JSON.toJSONString(JakartaServletUtil.getParams(request)))
                .returnCode(logData.get("code"))
                .returnMessage(logData.get("msg"))
                .returnResult(JSON.toJSONString(logData))
                .className(SecurityLoginController.class.getName())
                .methodName(methodName)
                .os(UserAgentUtil.parse(userAgentStr).getOs().toString())
                .browser(UserAgentUtil.parse(userAgentStr).getBrowser().toString())
                .build();
        String ip = JakartaServletUtil.getClientIP(request);
        if (StringUtils.isNotBlank(ip)) {
            securityOperationLog.setIp(ip);
            if (IpUtil.isIPv4(ip) && !Ipv4Util.isInnerIP(ip)) {
                IpRegionBean ipRegionBean = IpRegionUtil.parse(ip);
                securityOperationLog.setLocation(ipRegionBean.getCountry() + ipRegionBean.getProvince() + ipRegionBean.getCity() + ipRegionBean.getIsp());
            } else {
                securityOperationLog.setLocation("");
            }
        }
        return securityOperationLog;
    }

    @Override
    public void doLogin(String loginType, Object loginId, String tokenValue, SaLoginParameter loginParameter) {
        if (config.getOpenLog()) {
            Map<String, String> logData = new HashMap<>();
            logData.put("code", "0");
            logData.put("msg", "登录成功");
            SecurityOperationLog securityOperationLog = createOperationLog(I18nHelper.getMsg(LOG_LOGIN_TITLE_I18N_KEY, LOG_LOGIN_TITLE_MSG), logData, "login", Convert.toStr(loginId));
            applicationContext.publishEvent(new OperationLogEvent(securityOperationLog));
        }
    }

    @Override
    public void doLogout(String loginType, Object loginId, String tokenValue) {
        if (config.getOpenLog()) {
            Map<String, String> logData = new HashMap<>();
            logData.put("code", "0");
            logData.put("msg", "退出成功");
            SecurityOperationLog securityOperationLog = createOperationLog(I18nHelper.getMsg(LOG_LOGOUT_TITLE_I18N_KEY, LOG_LOGOUT_TITLE_MSG), logData, "logout", Convert.toStr(loginId));
            applicationContext.publishEvent(new OperationLogEvent(securityOperationLog));
        }
    }
}
