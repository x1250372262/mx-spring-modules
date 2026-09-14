package com.mx.spring.dev.config;

import cn.hutool.core.collection.CollUtil;
import com.mx.spring.dev.annotation.MxRequestMapping;
import com.mx.spring.dev.support.format.FormatRequestInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.SimpleMetadataReaderFactory;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 通用 Web MVC 配置：@MxRequestMapping 路径前缀 + 请求格式化拦截器。
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MxWebMvcConfig implements WebMvcConfigurer {

    private final MxConfig mxConfig;

    private final FormatRequestInterceptor formatRequestInterceptor;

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
    }
}
