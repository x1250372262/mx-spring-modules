package com.mx.spring.upload.adapter.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.upload.bean.FileInfo;
import com.mx.spring.upload.enums.ShowUrlTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.io.File;

import static com.mx.spring.dev.result.MxResult.create;
import static com.mx.spring.dev.result.MxResult.ok;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_ERROR;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_LOCAL_CONFIG_ERROR;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 本地文件上传
 */
public class LocalUploadAdapter extends AbstractUploadAdapter {

    private File fileStorageDir;

    @Override
    protected MxResult checkConfig() {
        if (StringUtils.isBlank(config.getShowUrl()) || StringUtils.isBlank(config.getLocal().getFileStoragePath())) {
            return create(UPLOAD_LOCAL_CONFIG_ERROR);
        }
        return ok();
    }

    @Override
    protected MxResult saveFile(File srcFile, FileInfo fileInfo) {
        if (fileStorageDir == null || !fileStorageDir.exists()) {
            fileStorageDir = FileUtil.mkdir(config.getLocal().getFileStoragePath());
        }
        try {
            File targetFile = new File(fileStorageDir, fileInfo.getNewFileName());
            if (!targetFile.getParentFile().exists()) {
                FileUtil.mkdir(targetFile.getParentFile());
            }
            FileUtil.writeBytes(FileUtil.readBytes(srcFile), targetFile);
            return ok();
        } catch (Exception e) {
            return create(UPLOAD_ERROR).msg(StrUtil.format(UPLOAD_ERROR.msg(), e.getMessage()));
        }
    }

    @Override
    protected String getShowUrl() {
        String showUrl = config.getShowUrl();
        if (StringUtils.isNotBlank(showUrl) && !showUrl.endsWith("/")) {
            showUrl += "/";
        }
        if (StringUtils.isNotBlank(config.getPrefix())
                && ShowUrlTypeEnum.STATICS.getValue().equals(config.getShowUrlType())) {
            showUrl += config.getPrefix() + "/";
        }
        return showUrl;
    }
}
