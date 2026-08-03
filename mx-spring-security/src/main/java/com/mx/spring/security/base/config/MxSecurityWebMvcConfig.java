package com.mx.spring.security.base.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.mx.spring.dev.annotation.MxRequestMapping;
import com.mx.spring.dev.config.MxConfig;
import com.mx.spring.dev.support.format.FormatRequestInterceptor;
import com.mx.spring.security.interceptor.SecurityUserInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.SimpleMetadataReaderFactory;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@Slf4j
@EnableConfigurationProperties(MxSecurityConfig.class)
public class MxSecurityWebMvcConfig implements WebMvcConfigurer {

    private final MxSecurityConfig mxSecurityConfig;

    private final SecurityUserInterceptor securityUserInterceptor;

    private final FormatRequestInterceptor formatRequestInterceptor;

    private final MxConfig mxConfig;


    private List<String> excludePathPatterns() {
        List<String> excludePathPatternList = ListUtil.toList("/mx/security/login/login",
                "/mx/security/login/logout",
                "/mx/security/scan/login/**",
                "/mx/upload/**",
                "/mx/task/**",
                "/mx/qrcode/**",
                "/druid/**");
        String excludePathPatterns = mxSecurityConfig.getExcludePathPatterns();
        if (StringUtils.isNotBlank(excludePathPatterns)) {
            excludePathPatternList.addAll(Arrays.asList(excludePathPatterns.split("\\|")));
        }
        return excludePathPatternList;
    }

    @Override
    public void configurePathMatch(@NonNull PathMatchConfigurer configurer) {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        SimpleMetadataReaderFactory readerFactory = new SimpleMetadataReaderFactory();
        List<String> basePackages = new ArrayList<>(Arrays.asList(mxConfig.getBasePackages()));
        basePackages.add("com.mx");
        for (String basePackage : basePackages) {
            String pattern = "classpath*:" + basePackage.replace('.', '/') + "/**/package-info.class";
            try {
                Resource[] resources = resolver.getResources(pattern);
                for (Resource resource : resources) {
                    try {
                        MetadataReader metadataReader = readerFactory.getMetadataReader(resource);
                        if (metadataReader.getAnnotationMetadata().hasAnnotation(MxRequestMapping.class.getName())) {
                            Map<String, Object> annotationMap = metadataReader.getAnnotationMetadata().getAnnotationAttributes(MxRequestMapping.class.getName());
                            if (CollUtil.isEmpty(annotationMap)) {
                                continue;
                            }
                            String prefix = (String) annotationMap.get("value");
                            String className = metadataReader.getClassMetadata().getClassName();
                            String packageName = className.substring(0, className.lastIndexOf('.'));
                            configurer.addPathPrefix(prefix, clazz -> clazz.getName().startsWith(packageName));
                            log.info("MxRequestMapping: [{}] -> {}", prefix, packageName);
                        }
                    } catch (Exception e) {
                        log.debug("解析异常: {}", e.getMessage());
                    }
                }
            } catch (Exception e) {
                log.debug("No package-info files found: {}", e.getMessage());
            }
        }
    }

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        if (mxConfig.isFormatRequest()) {
            registry.addInterceptor(formatRequestInterceptor).addPathPatterns("/**");
        }
        registry.addInterceptor(securityUserInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludePathPatterns());
    }
}
