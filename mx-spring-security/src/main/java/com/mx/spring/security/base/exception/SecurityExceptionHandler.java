package com.mx.spring.security.base.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.result.MxResult;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 安全相关异常处理。
 * <p>
 * 优先级必须高于 mx-spring-dev 的通用 {@code GlobalExceptionHandler}，
 * 否则登录/权限异常会被通用 advice 的 {@code Exception} 处理器吞掉。
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class SecurityExceptionHandler {

    /**
     * 登录异常 → 401
     */
    @ExceptionHandler(NotLoginException.class)
    public MxResult notLoginException(HttpServletRequest request, NotLoginException e) {
        log.error(e.getMessage(), e);
        return MxResult.create(Code.NOT_LOGIN);
    }

    /**
     * 权限异常 → 403
     */
    @ExceptionHandler({NotPermissionException.class, NotRoleException.class})
    public MxResult notPermissionException(HttpServletRequest request, Exception e) {
        log.error(e.getMessage(), e);
        return MxResult.create(Code.NOT_PERMISSION);
    }
}
