package com.mx.spring.security.base.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nAnnotationCache;
import com.mx.spring.dev.support.i18n.I18nHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
     * 静态资源不存在 → 404
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoResourceFoundException.class)
    public MxResult handleNoResourceFoundException(NoResourceFoundException e) {
        log.debug("请求的资源不存在: {}", e.getMessage());
        return MxResult.create(Code.ERROR.code()).msg("请求的资源不存在");
    }

    /**
     * 缺少必填参数 → 400
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public MxResult handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        log.warn("缺少请求参数: {}", e.getMessage());
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg("参数[" + e.getParameterName() + "]不能为空");
    }

    /**
     * 请求参数解析失败（如 JSON 格式错误、类型不匹配） → 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public MxResult handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("请求参数解析失败: {}", e.getMessage());
        return MxResult.create(Code.INVALID_PARAMETER.code()).msg("请求参数格式错误");
    }

    /**
     * 未知运行时异常 → 500
     */
    @ExceptionHandler(RuntimeException.class)
    public MxResult handleRuntimeException(RuntimeException e) {
        log.error("系统发生运行时异常", e);
        return MxResult.create(Code.SYSTEM_ERROR);
    }

    /**
     * 系统异常 → 500
     */
    @ExceptionHandler(Exception.class)
    public MxResult handleException(Exception e) {
        log.error("系统发生未知异常", e);
        return MxResult.create(Code.SYSTEM_ERROR);
    }

    /**
     * 业务异常 → 400
     */
    @ExceptionHandler(MxException.class)
    public MxResult handleMxException(MxException e) {
        String msg = e.getMessage();
        if (e.isI18nFlag()) {
            msg = I18nHelper.getMsg(e.getI18nKey(), msg);
        }
        return MxResult.create(e.getCode()).msg(msg);
    }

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

    // ==================== 参数校验异常（i18n 走缓存，无运行时反射） ====================

    /**
     * @RequestBody 参数校验异常 (@Valid) → 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public MxResult handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        BindingResult br = e.getBindingResult();
        List<Map<String, String>> errors = new ArrayList<>();
        for (FieldError fieldError : br.getFieldErrors()) {
            Map<String, String> error = new HashMap<>();
            error.put("field", fieldError.getField());
            String i18nKey = getFieldI18nKey(br.getTarget(), fieldError);
            error.put("msg", I18nHelper.getMsg(i18nKey, fieldError.getDefaultMessage()));
            errors.add(error);
        }
        return MxResult.create(Code.INVALID_PARAMETER.code()).data(errors);
    }

    /**
     * Spring 6.1+ @RequestParam / @PathVariable 方法参数校验异常 → 400
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public MxResult handleHandlerMethodValidationException(HandlerMethodValidationException e) {
        return MxResult.create(Code.INVALID_PARAMETER.code());
    }

    /**
     * @RequestParam / @PathVariable 参数校验异常 (JSR-303) → 400
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public MxResult handleConstraintViolationException(ConstraintViolationException e) {
        log.warn("ConstraintViolationException:", e);

        List<Map<String, String>> errors = e.getConstraintViolations().stream()
                .map(v -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("field", getFieldNameFromPath(v.getPropertyPath()));
                    map.put("msg", I18nHelper.getMsg(I18nAnnotationCache.getParamKey(v), v.getMessage()));
                    return map;
                })
                .toList();

        return MxResult.create(Code.INVALID_PARAMETER.code()).data(errors);
    }

    /**
     * 表单参数绑定异常 (GET请求参数绑定到对象) → 400
     */
    @ExceptionHandler(BindException.class)
    public MxResult handleBindException(BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        List<Map<String, String>> errors = new ArrayList<>();
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            Map<String, String> error = new HashMap<>();
            error.put("field", fieldError.getField());
            error.put("msg", I18nHelper.getMsg(
                    getFieldI18nKey(bindingResult.getTarget(), fieldError),
                    fieldError.getDefaultMessage()));
            errors.add(error);
        }
        return MxResult.create(Code.INVALID_PARAMETER.code()).data(errors);
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 从 PropertyPath 提取字段路径，去除方法名前缀。
     * 例如: "saveUser.name" → "name", "saveUser.user.age" → "user.age"
     */
    private String getFieldNameFromPath(Path path) {
        String pathStr = path.toString();
        for (Path.Node node : path) {
            if (node.getKind() == ElementKind.METHOD) {
                int dotIndex = pathStr.indexOf('.');
                return dotIndex >= 0 ? pathStr.substring(dotIndex + 1) : pathStr;
            }
        }
        return pathStr;
    }

    /**
     * 从 FieldError 提取 i18n key。
     * 约束类名取自 getCodes() 最后一位（最通用的错误码，即注解类名），配合缓存避免重复反射。
     */
    private String getFieldI18nKey(Object target, FieldError fieldError) {
        if (target == null) {
            return null;
        }
        String[] codes = fieldError.getCodes();
        if (codes == null || codes.length == 0) {
            return null;
        }
        return I18nAnnotationCache.getFieldKey(target.getClass(), fieldError.getField(), codes[codes.length - 1]);
    }
}
