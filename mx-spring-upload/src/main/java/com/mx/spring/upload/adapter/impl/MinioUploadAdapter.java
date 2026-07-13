package com.mx.spring.upload.adapter.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.upload.UploadConfig;
import com.mx.spring.upload.bean.FileInfo;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.InputStream;

import static com.mx.spring.dev.result.MxResult.create;
import static com.mx.spring.dev.result.MxResult.ok;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_ERROR;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_MINIO_CONFIG_ERROR;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: minio上传文件
 */
public class MinioUploadAdapter extends AbstractUploadAdapter {

    private MinioClient minioClient;

    @Override
    protected MxResult checkConfig() {
        UploadConfig.Minio minio = config.getMinio();
        if (StringUtils.isBlank(minio.getAccessKey()) || StringUtils.isBlank(minio.getSecretKey())
                || StringUtils.isBlank(config.getShowUrl()) || StringUtils.isBlank(minio.getBucket())) {
            return create(UPLOAD_MINIO_CONFIG_ERROR);
        }
        return ok();
    }

    @Override
    protected MxResult saveFile(File srcFile, FileInfo fileInfo) {
        if (minioClient == null) {
            UploadConfig.Minio minio = config.getMinio();
            minioClient = MinioClient.builder().endpoint(config.getShowUrl())
                    .credentials(minio.getAccessKey(), minio.getSecretKey()).build();
        }
        String fileName = fileInfo.getNewFileName();
        if (StringUtils.isNotBlank(config.getPrefix())) {
            fileName = config.getPrefix() + fileName;
        }
        try (InputStream in = FileUtil.getInputStream(srcFile.toPath())) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(config.getMinio().getBucket()).object(fileName)
                    .stream(in, fileInfo.getFileSize(), -1)
                    .contentType(fileInfo.getType()).build());
            return ok();
        } catch (Exception e) {
            return create(UPLOAD_ERROR).msg(StrUtil.format(UPLOAD_ERROR.msg(), e.getMessage()));
        }
    }

    @Override
    protected String getShowUrl() {
        return config.getShowUrl() + config.getMinio().getBucket() + "/" + config.getPrefix() + "/";
    }
}
