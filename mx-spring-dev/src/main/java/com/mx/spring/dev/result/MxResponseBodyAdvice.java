package com.mx.spring.dev.result;

import com.mx.spring.dev.annotation.IgnoreResponseAdvice;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

/**
 * 统一响应包装器。
 *
 * 自动将 Controller 返回值包装成 MxResult。
 *
 * 自动包装：
 * <ul>
 *     <li>普通对象 -> MxResult.okData()</li>
 *     <li>null / void -> MxResult.ok()</li>
 * </ul>
 *
 * 自动放行：
 * <ul>
 *     <li>MxResult</li>
 *     <li>ResponseEntity</li>
 *     <li>Resource（文件下载）</li>
 *     <li>StreamingResponseBody</li>
 *     <li>SseEmitter</li>
 *     <li>ProblemDetail</li>
 *     <li>ErrorResponse</li>
 *     <li>@IgnoreResponseAdvice</li>
 * </ul>
 *
 * @Author: mengxiang
 */
@RestControllerAdvice
public class MxResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    /**
     * 判断当前 Controller / 方法是否启用统一响应包装。
     */
    @Override
    public boolean supports(MethodParameter returnType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
        return !returnType.hasMethodAnnotation(IgnoreResponseAdvice.class)
                && !returnType.getContainingClass().isAnnotationPresent(IgnoreResponseAdvice.class);
    }

    /**
     * 对 Controller 返回值进行统一包装。
     */
    @Override
    public Object beforeBodyWrite(Object body,
                                  @NonNull MethodParameter returnType,
                                  @NonNull MediaType selectedContentType,
                                  @NonNull Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  @NonNull ServerHttpRequest request,
                                  @NonNull ServerHttpResponse response) {

        // 已经包装过
        if (body instanceof MxResult) {
            return body;
        }
        // ResponseEntity 自己控制状态码和响应头
        if (body instanceof ResponseEntity) {
            return body;
        }
        // Spring Boot 3 标准错误对象
        if (body instanceof ProblemDetail || body instanceof ErrorResponse) {
            return body;
        }
        // 文件下载
        if (body instanceof Resource) {
            return body;
        }
        // SSE / Streaming
        if (body instanceof SseEmitter || body instanceof StreamingResponseBody) {
            return body;
        }
        // void 或返回 null
        if (body == null) {
            return MxResult.ok();
        }
        // String 特殊处理，否则 StringHttpMessageConverter 会抛异常
        if (body instanceof String str) {
            return MxResult.okData(str).toJson();
        }
        // 普通对象统一包装
        return MxResult.okData(body);
    }

}