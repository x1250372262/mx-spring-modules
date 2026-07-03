package com.mx.spring.security.interceptor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.exception.*;
import cn.dev33.satoken.stp.StpUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.code.ICode;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.util.PathMatchUtil;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.annotation.NoLogin;
import com.mx.spring.security.base.annotation.NoPermission;
import com.mx.spring.security.base.code.SecurityCode;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.exception.MxLockException;
import com.mx.spring.security.base.exception.MxLoginException;
import com.mx.spring.security.base.exception.MxNoUpdateDefaultPasswordException;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.handler.ILoginHandler;
import com.mx.spring.security.web.mapper.ISecurityUserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Objects;

import static com.mx.spring.dev.constants.Constants.XG;
import static com.mx.spring.security.base.constant.SecurityConstants.UPDATE_PASSWORD_MODE_DEFAULT;

@Component
@RequiredArgsConstructor
public class SecurityUserInterceptor implements HandlerInterceptor {

    private final ISecurityUserMapper iSecurityUserMapper;
    private final SaUtil saUtil;
    private final MxSecurityConfig securityConfig;
    private final ILoginHandler loginHandler;

    /**
     * 检查路径 返回true代表不验证
     *
     * @param requestUri
     * @return
     */
    private boolean checkPath(String requestUri) {
        if (requestUri.endsWith(XG)) {
            requestUri = requestUri.substring(0, requestUri.length() - 1);
        }
        String excludePathPatterns = securityConfig.getExcludePathPatterns();
        if (StringUtils.isBlank(excludePathPatterns)) {
            return false;
        }
        String[] excludePathPatternArray = excludePathPatterns.split("\\|");
        if (excludePathPatternArray.length == 0) {
            return false;
        }
        boolean flag = false;
        for (String excludePathPattern : excludePathPatternArray) {
            flag = PathMatchUtil.isMatch(requestUri, excludePathPattern);
            if (flag) {
                break;
            }
        }
        return flag;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler)
            throws Exception {

        String requestUri = request.getRequestURI();
        if (checkPath(requestUri)) {
            return true;
        }
        try {
            if (handler instanceof HandlerMethod handlerMethod) {
                Method method = handlerMethod.getMethod();
                Class<?> targetClass = method.getDeclaringClass();

                //有NoLogin注解就不验证
                NoLogin annotation = method.getAnnotation(NoLogin.class);
                if (annotation != null) {
                    return true;
                }
                annotation = targetClass.getAnnotation(NoLogin.class);
                if (annotation != null) {
                    return true;
                }
                StpUtil.checkLogin();
                // 登录成功后：检查权限、锁定、默认密码
                SecurityUser securityUser = iSecurityUserMapper.selectById(saUtil.loginId());
                if (securityUser == null) {
                    throw new NotLoginException(Code.NOT_LOGIN.msg(), null, null);
                }
                if (Objects.equals(Constants.BOOL_TRUE, securityUser.getDisableStatus())) {
                    throw new MxLoginException(SecurityCode.SECURITY_LOGIN_USER_DISABLE.msg());
                }
                //权限拦截
                checkPermission(targetClass, method);
                //检查锁定
                checkLock(securityUser);
                //检查是否修改默认密码
                checkDefaultPassword(request, securityUser);
                //自定义检查
                loginHandler.checkLoginCustom(securityUser);
            }
        } catch (StopMatchException e) {
            // 停止匹配，进入Controller
            return true;
        } catch (BackResultException e) {
            if (response.getContentType() == null) {
                response.setContentType("text/plain; charset=utf-8");
            }
            print(response, Code.ERROR);
            return false;
        } catch (NotLoginException | SaTokenContextException | MxLoginException notLoginException) {
            print(response, Code.NOT_LOGIN);
            return false;
        } catch (NotPermissionException | NotRoleException notPermissionException) {
            print(response, Code.NOT_PERMISSION);
            return false;
        } catch (MxLockException lockException) {
            print(response, Code.LOCKED);
            return false;
        } catch (MxNoUpdateDefaultPasswordException noUpdateDefaultPasswordException) {
            print(response, Code.NO_UPDATE_DEFAULT_PASSWORD);
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    private void print(HttpServletResponse response, ICode iCode) throws IOException {
        if (response.getContentType() == null) {
            response.setContentType("text/plain; charset=utf-8");
        }
        response.getWriter().print(MxResult.create(iCode).toJson());
    }

    /**
     * 检查是否修改默认密码
     *
     * @param securityUser
     */
    private void checkDefaultPassword(HttpServletRequest request, SecurityUser securityUser) throws Exception {
        String model = request.getParameter("mode");
        boolean flag = securityConfig.getCheckDefaultPassword() && (StringUtils.isBlank(model) || UPDATE_PASSWORD_MODE_DEFAULT.equals(model));
        if (flag && saUtil.checkDefaultPassword(securityUser.getId())) {
            throw new MxNoUpdateDefaultPasswordException((SecurityCode.SECURITY_LOGIN_USER_NO_UPDATE_DEFAULT_PASSWORD.msg()));
        }
    }


    /**
     * 检查锁定
     *
     * @param securityUser
     */
    private void checkLock(SecurityUser securityUser) throws Exception {
        if (securityConfig.getCheckLock() && saUtil.checkLock(securityUser.getId())) {
            throw new MxLockException(SecurityCode.SECURITY_LOGIN_USER_LOCK_SCREEN.msg());
        }
    }


    /**
     * 检查权限
     *
     * @param method
     */
    private void checkPermission(Class<?> targetClass, Method method) {
        //有NoPermission注解就不验证
        NoPermission noPermission = method.getAnnotation(NoPermission.class);
        if (noPermission != null) {
            return;
        }
        noPermission = targetClass.getAnnotation(NoPermission.class);
        if (noPermission != null) {
            return;
        }
        SaCheckPermission saCheckPermission = method.getAnnotation(SaCheckPermission.class);
        if (saCheckPermission == null) {
            saCheckPermission = targetClass.getAnnotation(SaCheckPermission.class);
        }
        if (saCheckPermission == null) {
            return;
        }
        String[] permission = saCheckPermission.value();
        if (permission == null || permission.length == 0) {
            return;
        }
        if (SaMode.OR == saCheckPermission.mode()) {
            StpUtil.checkPermissionOr(permission);
        } else {
            StpUtil.checkPermissionAnd(permission);
        }
    }
}
