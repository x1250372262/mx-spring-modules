package com.mx.spring.dev.support.format;

import com.mx.spring.dev.support.json.JSON;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.StopWatch;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 格式化请求拦截器
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class FormatRequestInterceptor implements HandlerInterceptor {

    private static final ThreadLocal<StopWatch> STOP_WATCH_TL = new ThreadLocal<>();

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        if (!(handler instanceof HandlerMethod hm)) {
            return true;
        }
        log.info("=============== Start ===============");
        log.info("请求URL: {}:{}", request.getMethod(), request.getRequestURI());
        log.info("执行方法: {}.{}", hm.getBeanType().getName(), hm.getMethod().getName());
        log.info("请求 IP: {}", request.getRemoteAddr());
        log.info("请求参数: {}", JSON.toJSONString(request.getParameterMap(), true));
        StopWatch stopWatch = new StopWatch();
        STOP_WATCH_TL.set(stopWatch);
        stopWatch.start();
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod)) {
            return;
        }
        try {
            StopWatch stopWatch = STOP_WATCH_TL.get();
            if (stopWatch != null) {
                stopWatch.stop();
                log.info("执行耗时: {} ms", stopWatch.getDuration().toMillis());
                log.info("=============== End ===============");
            }
        } finally {
            STOP_WATCH_TL.remove();
        }
    }

}
