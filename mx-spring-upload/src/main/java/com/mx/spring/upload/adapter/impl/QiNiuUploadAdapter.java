package com.mx.spring.upload.adapter.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.upload.UploadConfig;
import com.mx.spring.upload.bean.FileInfo;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.InputStream;

import static com.mx.spring.dev.result.MxResult.create;
import static com.mx.spring.dev.result.MxResult.ok;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_ERROR;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_QINIU_CONFIG_ERROR;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 七牛上传文件
 */
public class QiNiuUploadAdapter extends AbstractUploadAdapter {

    private UploadManager uploadManager;
    private Auth auth;

    @Override
    protected MxResult checkConfig() {
        UploadConfig.Qiniu qiniu = config.getQiniu();
        if (StringUtils.isBlank(config.getShowUrl()) || StringUtils.isBlank(qiniu.getAccessKey())
                || StringUtils.isBlank(qiniu.getSecretKey()) || StringUtils.isBlank(qiniu.getBucket())) {
            return create(UPLOAD_QINIU_CONFIG_ERROR);
        }
        return ok();
    }

    @Override
    protected MxResult saveFile(File srcFile, FileInfo fileInfo) {
        if (uploadManager == null || auth == null) {
            UploadConfig.Qiniu qiniu = config.getQiniu();
            auth = Auth.create(qiniu.getAccessKey(), qiniu.getSecretKey());
            Configuration cfg = new Configuration(Region.createWithRegionId(qiniu.getRegion()));
            uploadManager = new UploadManager(cfg);
        }
        String upToken = auth.uploadToken(config.getQiniu().getBucket());
        String fileName = fileInfo.getNewFileName();
        if (StringUtils.isNotBlank(config.getPrefix())) {
            fileName = config.getPrefix() + fileName;
        }
        try (InputStream in = FileUtil.getInputStream(srcFile.toPath())) {
            uploadManager.put(in, fileName, upToken, null, null);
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
