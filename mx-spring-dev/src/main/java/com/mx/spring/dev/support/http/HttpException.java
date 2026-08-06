package com.mx.spring.dev.support.http;

/**
 * HTTP 请求异常
 *
 * @Author: xujianpeng.
 * @Date 2026/8/6.
 */
public class HttpException extends RuntimeException {

    public HttpException(String message) {
        super(message);
    }

    public HttpException(String message, Throwable cause) {
        super(message, cause);
    }
}
