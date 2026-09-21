package com.mx.spring.security.base.config;

import com.mx.spring.security.interceptor.SecurityUserInterceptor;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 安全拦截器注册。通用 MVC 能力（路径前缀、请求格式化）见 mx-spring-dev 的 {@code MxWebMvcConfig}。
 */
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(MxSecurityConfig.class)
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class MxSecurityWebMvcConfig implements WebMvcConfigurer {

    private final MxSecurityConfig mxSecurityConfig;

    private final SecurityUserInterceptor securityUserInterceptor;

    private List<String> excludePathPatterns() {
        List<String> excludePathPatternList = new ArrayList<>(List.of(
                "/mx/security/login/login",
                "/mx/security/login/logout",
                "/mx/security/scan/login/**",
                "/mx/security/sso/code",
                "/mx/security/sso/exchange",
                "/mx/upload/**",
                "/mx/qrcode/**",
                "/druid/**"));
        String excludePathPatterns = mxSecurityConfig.getExcludePathPatterns();
        if (StringUtils.isNotBlank(excludePathPatterns)) {
            excludePathPatternList.addAll(Arrays.asList(excludePathPatterns.split("\\|")));
        }
        return excludePathPatternList;
    }

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(securityUserInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludePathPatterns());
    }
}
