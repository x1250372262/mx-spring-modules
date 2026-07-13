package com.mx.spring.upload.adapter.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.upload.UploadConfig;
import com.mx.spring.upload.bean.FileInfo;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.InputStream;

import static com.mx.spring.dev.result.MxResult.create;
import static com.mx.spring.dev.result.MxResult.ok;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_ALI_CONFIG_ERROR;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_ERROR;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 阿里文件上传
 */
public class AliUploadAdapter extends AbstractUploadAdapter {

    private OSS ossClient;

    @Override
    protected MxResult checkConfig() {
        UploadConfig.Ali ali = config.getAli();
        if (StringUtils.isBlank(config.getShowUrl()) || StringUtils.isBlank(ali.getAccessKeyId())
                || StringUtils.isBlank(ali.getAccessKeySecret()) || StringUtils.isBlank(ali.getBucket())
                || StringUtils.isBlank(ali.getEndpoint())) {
            return create(UPLOAD_ALI_CONFIG_ERROR);
        }
        return ok();
    }

    @Override
    protected MxResult saveFile(File srcFile, FileInfo fileInfo) {
        if (ossClient == null) {
            UploadConfig.Ali ali = config.getAli();
            ossClient = new OSSClientBuilder().build(ali.getEndpoint(), ali.getAccessKeyId(), ali.getAccessKeySecret());
        }
        String fileName = fileInfo.getNewFileName();
        if (StringUtils.isNotBlank(config.getPrefix())) {
            fileName = config.getPrefix() + fileName;
        }
        try (InputStream in = FileUtil.getInputStream(srcFile.toPath())) {
            PutObjectRequest req = new PutObjectRequest(config.getAli().getBucket(), fileName, in);
            ossClient.putObject(req);
            return ok();
        } catch (Exception e) {
            return create(UPLOAD_ERROR).msg(StrUtil.format(UPLOAD_ERROR.msg(), e.getMessage()));
        }
    }

    @Override
    protected String getShowUrl() {
        return defaultShowUrl();
    }
}
