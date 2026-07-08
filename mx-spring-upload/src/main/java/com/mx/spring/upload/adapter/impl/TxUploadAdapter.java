package com.mx.spring.upload.adapter.impl;

import com.mx.spring.dev.result.MxResult;
import com.mx.spring.upload.UploadConfig;
import com.mx.spring.upload.bean.FileInfo;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
import org.apache.commons.lang3.StringUtils;

import java.io.File;

import static com.mx.spring.dev.result.MxResult.create;
import static com.mx.spring.dev.result.MxResult.ok;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_TX_CONFIG_ERROR;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 腾讯上传文件
 */
public class TxUploadAdapter extends AbstractUploadAdapter {

    private COSClient cosClient;

    @Override
    protected MxResult checkConfig() {
        UploadConfig.Tx tx = config.getTx();
        if (StringUtils.isBlank(config.getShowUrl()) || StringUtils.isBlank(tx.getSecretId())
                || StringUtils.isBlank(tx.getSecretKey()) || StringUtils.isBlank(tx.getBucket())
                || StringUtils.isBlank(tx.getRegion())) {
            return create(UPLOAD_TX_CONFIG_ERROR);
        }
        return ok();
    }

    @Override
    protected MxResult saveFile(File srcFile, FileInfo fileInfo) {
        if (cosClient == null) {
            UploadConfig.Tx tx = config.getTx();
            COSCredentials cred = new BasicCOSCredentials(tx.getSecretId(), tx.getSecretKey());
            cosClient = new COSClient(cred, new ClientConfig(new Region(tx.getRegion())));
        }
        String fileName = fileInfo.getNewFileName();
        if (StringUtils.isNotBlank(config.getPrefix())) {
            fileName = config.getPrefix() + fileName;
        }
        cosClient.putObject(new PutObjectRequest(config.getTx().getBucket(), fileName, srcFile));
        return ok();
    }

    @Override
    protected String getShowUrl() {
        return defaultShowUrl();
    }
}
