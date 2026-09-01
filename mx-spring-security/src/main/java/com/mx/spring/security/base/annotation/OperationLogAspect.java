package com.mx.spring.security.base.annotation;

import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.dev.support.ip2region.IpRegionBean;
import com.mx.spring.dev.support.ip2region.IpRegionUtil;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.dev.support.json.JSONObject;
import com.mx.spring.dev.util.IpUtil;
import com.mx.spring.dev.util.WebUtil;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.bean.LoginUser;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.OperationType;
import com.mx.spring.security.base.enums.ResourceType;
import com.mx.spring.security.base.model.SecurityOperationLog;
import com.mx.spring.security.event.OperationLogEvent;
import com.mx.spring.security.handler.IResourceHandler;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final ApplicationContext applicationContext;
    private final SaUtil saUtil;
    private final MxSecurityConfig securityConfig;
    private final IResourceHandler resourceHandler;

    private final ThreadLocal<LoginUser> preUser = new ThreadLocal<>();

    @Pointcut(value = "@annotation(com.mx.spring.security.base.annotation.OperationLog)")
    public void operationLog() {
    }

    @Before("operationLog()")
    public void doBefore() {
        preUser.set(saUtil.user());
    }

    @AfterReturning(value = "operationLog()", returning = "ret")
    public void doAfter(JoinPoint joinPoint, Object ret) {
        if (securityConfig.isOpenLog()) {
            handlerLog(joinPoint, ret, null);
        }
    }

    @AfterThrowing(value = "operationLog()", throwing = "e")
    public void doAfterThrowable(JoinPoint joinPoint, Throwable e) {
        if (securityConfig.isOpenLog()) {
            handlerLog(joinPoint, null, e);
        }
    }

    private void handlerLog(JoinPoint joinPoint, Object ret, Throwable e) {
        try {
            Signature signature = joinPoint.getSignature();
            MethodSignature methodSignature = (MethodSignature) signature;
            Method method = methodSignature.getMethod();
            if (method == null) {
                return;
            }
            OperationLog operationLog = method.getAnnotation(OperationLog.class);
            if (operationLog == null) {
                return;
            }
            // 返回值：先处理异常，再处理正常返回
            String returnCode;
            String returnMsg;
            String returnResult;
            if (e != null) {
                returnCode = e instanceof MxException mxEx ? mxEx.getCode() : Code.ERROR.code();
                returnMsg = e.getMessage();
                JSONObject jsonObject = JSONObject.create();
                jsonObject.put("code",returnCode);
                jsonObject.put("msg",returnMsg);
                returnResult = jsonObject.toJsonString();
            } else if (ret instanceof MxResult mxResult) {
                returnCode = mxResult.code();
                returnMsg = mxResult.msg();
                returnResult = mxResult.toJson();
            } else {
                returnCode = Code.SUCCESS.code();
                returnMsg = "操作成功";
                returnResult = ret != null ? JSON.toJSONString(ret) : "";
            }
            String userId = "未知";
            String userName = "未知";
            boolean isLogin = false;
            // 登出后 saUtil.user() 为 null，用 @Before 中预先捕获的用户信息兜底
            LoginUser loginUser = saUtil.user();
            if (loginUser == null) {
                loginUser = preUser.get();
            }
            HttpServletRequest request = WebUtil.getRequest();
            if (loginUser != null) {
                isLogin = true;
                userId = loginUser.getId();
                userName = StringUtils.defaultIfBlank(loginUser.getRealName(), loginUser.getUserName());
            } else {
                if (operationLog.operationType() == OperationType.LOGIN) {
                    //先看看是不是普通登录 不是的话就是扫码登录
                    String parameter = StringUtils.defaultIfBlank(request.getParameter("userName"), request.getParameter("loginId"));
                    if (StringUtils.isNotBlank(parameter)) {
                        userId = parameter;
                        userName = parameter;
                    }
                }
            }
            UserAgent userAgent = UserAgentUtil.parse(request.getHeader("user-agent"));
            // *========数据库日志=========*//
            String resourceId;
            if (isLogin) {
                resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.LOG, userId), securityConfig.getClient());
            } else {
                resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceIdNoLogin(ResourceType.LOG, JakartaServletUtil.getParamMap(request)), securityConfig.getClient());
            }
            SecurityOperationLog securityOperationLog = SecurityOperationLog.builder()
                    .id(IdUtil.fastSimpleUUID())
                    .title(I18nHelper.getMsg(operationLog.i18nKey(), operationLog.title()))
                    .resourceId(resourceId)
                    .type(operationLog.operationType().name())
                    .typeName(I18nHelper.getMsg(operationLog.operationType().i18nKey(), operationLog.operationType().value()))
                    .userId(userId)
                    .userName(userName)
                    .createTime(System.currentTimeMillis())
                    .requestUrl(request.getRequestURI())
                    .requestParam(JSON.toJSONString(JakartaServletUtil.getParams(request)))
                    .returnCode(returnCode)
                    .returnMessage(returnMsg)
                    .returnResult(returnResult)
                    .className(signature.getDeclaringTypeName())
                    .methodName(method.getName())
                    .os(userAgent.getOs().toString())
                    .browser(userAgent.getBrowser().toString())
                    .client(securityConfig.getClient())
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
            applicationContext.publishEvent(new OperationLogEvent(this,securityOperationLog));
        } catch (Exception exp) {
            log.error("==日志记录异常==");
            log.error("异常信息:{}", exp.getMessage());
        }
    }
}
