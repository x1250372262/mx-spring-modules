package com.mx.spring.face.config;

import com.mx.spring.face.core.IFaceEngine;
import com.mx.spring.face.support.FaceEnginePool;
import org.opencv.objdetect.FaceDetectorYN;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 人脸识别自动配置
 * <p>
 * {@code @ConditionalOnClass} 不能省：若使用方排除了 opencv 依赖（或者用了只含 Java API 的替代包），
 * 本配置应当安静地不装配，而不是在启动时抛 {@code NoClassDefFoundError}。
 *
 * @author mengxiang
 */
@AutoConfiguration
@ConditionalOnClass({FaceDetectorYN.class, nu.pattern.OpenCV.class})
@EnableConfigurationProperties(FaceConfig.class)
@ConditionalOnProperty(prefix = "mx.face", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MxFaceAutoConfiguration {

    /**
     * 人脸识别引擎，默认使用对象池包装 OpenCV 实现
     * <p>
     * 模型未配置时使用模块内置模型；引擎在构造时加载模型，因此模型问题会在启动阶段直接暴露。
     */
    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean(IFaceEngine.class)
    public IFaceEngine faceEngine(FaceConfig config) {
        return new FaceEnginePool(config);
    }

}
