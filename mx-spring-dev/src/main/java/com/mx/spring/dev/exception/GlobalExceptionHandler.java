package com.mx.spring.dev.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.dev.support.i18n.I18nKey;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.util.ReflectionUtils;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.lang.reflect.Field;
import java.util.stream.Collectors;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 请求方式不支持 → 405
     */
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public MxResult handleException(HttpRequestMethodNotSupportedException e) {
        log.error(e.getMessage(), e);
        return MxResult.create(Code.NOT_SUPPORT_REQUEST.code()).msg(StrUtil.format(Code.NOT_SUPPORT_REQUEST.msg(), e.getMethod()));
    }

    /**
     * 静态资源不存在 → 404（不打印日志，避免浏览器探测请求刷屏）
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoResourceFoundException.class)
    public MxResult handleNoResourceFoundException(NoResourceFoundException e) {
        log.warn("请求的资源不存在: {}", e.getMessage());
        return MxResult.create(Code.ERROR.code()).msg("请求的资源不存在");
    }

    /**
     * 缺少必填参数 → 400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public MxResult handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        log.warn("缺少请求参数: {}", e.getMessage());
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg("参数[" + e.getParameterName() + "]不能为空");
    }

    /**
     * 请求参数解析失败（如 JSON 格式错误、类型不匹配） → 400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public MxResult handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("请求参数解析失败: {}", e.getMessage());
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg("请求参数格式错误");
    }

    /**
     * 未知运行时异常 → 500
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(RuntimeException.class)
    public MxResult handleRuntimeException(RuntimeException e) {
        // 优化：部分异常 getMessage() 为 null，统一打印前缀避免日志出现孤立的 null
        log.error("系统发生运行时异常", e);
        return MxResult.create(Code.SYSTEM_ERROR);
    }

    /**
     * 系统异常 → 500
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public MxResult handleException(Exception e) {
        log.error("系统发生未知异常", e);
        return MxResult.create(Code.SYSTEM_ERROR);
    }

    /**
     * 业务异常 → 400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MxException.class)
    public MxResult businessException(MxException e) {
        log.warn("业务异常: {}", e.getMessage());
        return MxResult.create(Code.SYSTEM_ERROR);
    }

    /**
     * 登录异常 → 401
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(NotLoginException.class)
    public MxResult notLoginException(HttpServletRequest request, NotLoginException e) {
        log.error(e.getMessage(), e);
        return MxResult.create(Code.NOT_LOGIN);
    }

    /**
     * 权限异常 → 403
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler({NotPermissionException.class, NotRoleException.class})
    public MxResult notPermissionException(HttpServletRequest request, Exception e) {
        log.error(e.getMessage(), e);
        return MxResult.create(Code.NOT_PERMISSION);
    }

    /**
     * @RequestBody 参数校验异常 → 400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public MxResult handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        String message = getFirstValidErrorMessage(bindingResult);
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg(message);
    }

    /**
     * Spring 6.1+ @RequestParam / @PathVariable 方法参数校验异常 → 400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HandlerMethodValidationException.class)
    public MxResult handleHandlerMethodValidationException(HandlerMethodValidationException e) {
        log.warn("参数校验失败: ", e);
        String message = e.getAllValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream())
                .findFirst()
                .map(MessageSourceResolvable::getDefaultMessage)
                .orElse("参数校验失败");
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg(message);
    }

    /**
     * @RequestParam / @PathVariable 参数校验异常 → 400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public MxResult handleConstraintViolationException(ConstraintViolationException e) {
        log.warn("ConstraintViolationException:", e);
        // 优化：只取第一条错误信息返回给前端，避免拼接冗长或敏感信息
        String message = e.getConstraintViolations().stream()
                .findFirst()
                .map(v -> I18nHelper.getMsg(getI18nKey(v), v.getMessage()))
                .orElse("参数校验失败");
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg(message);
    }

    /**
     * 表单参数绑定异常 → 400
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BindException.class)
    public MxResult handleBindException(BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        String message = getFirstValidErrorMessage(bindingResult);
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg(message);
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 提取 BindingResult 中的第一条错误信息
     */
    private String getFirstValidErrorMessage(BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            FieldError fieldError = bindingResult.getFieldError();
            if (fieldError != null) {
                String i18nKey = getI18nKey(bindingResult, fieldError.getField());
                return I18nHelper.getMsg(i18nKey, fieldError.getDefaultMessage());
            }
        }
        return "参数校验失败";
    }

    /**
     * 从 BindingResult 中提取 I18nKey
     * 优化：使用 ReflectionUtils 兼容父类字段查找
     */
    private String getI18nKey(BindingResult bindingResult, String fieldName) {
        Object target = bindingResult.getTarget();
        if (target == null) {
            return null;
        }
        Field field = ReflectionUtils.findField(target.getClass(), fieldName);
        if (field != null) {
            I18nKey annotation = field.getAnnotation(I18nKey.class);
            return annotation != null ? annotation.value() : null;
        }
        return null;
    }

    /**
     * 从 ConstraintViolation 中提取 I18nKey
     * 优化：使用 ReflectionUtils 兼容父类字段查找
     */
    private String getI18nKey(ConstraintViolation<?> v) {
        Field field = ReflectionUtils.findField(v.getRootBeanClass(), v.getPropertyPath().toString());
        if (field != null) {
            I18nKey annotation = field.getAnnotation(I18nKey.class);
            return annotation != null ? annotation.value() : null;
        }
        return null;
    }
}