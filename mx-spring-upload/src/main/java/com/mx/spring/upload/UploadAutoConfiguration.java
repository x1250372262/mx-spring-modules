package com.mx.spring.upload;

import com.mx.spring.upload.adapter.IUploadAdapter;
import com.mx.spring.upload.adapter.impl.*;
import com.mx.spring.upload.enums.AdapterEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 上传文件自动配置
 */
@Slf4j
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(UploadConfig.class)
public class UploadAutoConfiguration {

    private final UploadConfig uploadConfig;

    @Bean
    public IUploadAdapter uploadAdapter() {
        AdapterEnum type = AdapterEnum.fromValue(uploadConfig.getType());
        AbstractUploadAdapter adapter = switch (type) {
            case LOCAL -> new LocalUploadAdapter();
            case MINIO -> new MinioUploadAdapter();
            case QI_NIU -> new QiNiuUploadAdapter();
            case TX -> new TxUploadAdapter();
            case ALI -> new AliUploadAdapter();
            default -> createCustomAdapter(uploadConfig.getType());
        };
        adapter.setConfig(uploadConfig);
        log.info("文件上传适配器: {}", uploadConfig.getType());
        return adapter;
    }

    @Bean
    public UploadService uploadService(IUploadAdapter uploadAdapter) {
        return new UploadService(uploadAdapter, uploadConfig);
    }

    private AbstractUploadAdapter createCustomAdapter(String type) {
        try {
            Class<?> clz = Class.forName(type);
            return (AbstractUploadAdapter) clz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("自定义上传适配器实例化失败: " + type, e);
        }
    }
}
