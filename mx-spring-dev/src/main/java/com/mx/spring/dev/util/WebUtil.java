package com.mx.spring.dev.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: web工具类
 */
public class WebUtil {

    /**
     * 是否ajax请求
     *
     * @param request
     * @return
     */
    public static boolean isAjax(HttpServletRequest request) {
        String requestHeader = request.getHeader("X-Requested-With");
        return StringUtils.isNotBlank(requestHeader) && "XMLHttpRequest".equalsIgnoreCase(requestHeader);
    }

    /**
     * 构建baseurl
     *
     * @return
     */
    public static String baseUrl() {
        HttpServletRequest request = getRequest();
        //协议 :// ip地址 ：端口号 /
        return request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
    }

    /**
     * 获取request
     *
     * @return HttpServletRequest
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("不在Web请求上下文中，无法获取HttpServletRequest");
        }
        return attributes.getRequest();
    }

    /**
     * 获取response
     *
     * @return HttpServletResponse
     */
    public static HttpServletResponse getResponse() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("不在Web请求上下文中，无法获取HttpServletResponse");
        }
        return attributes.getResponse();
    }

    /**
     * 获取session
     *
     * @return
     */
    public static HttpSession session() {
        return getRequest().getSession();
    }
}
