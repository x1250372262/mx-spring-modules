package com.mx.spring.upload;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.upload.adapter.IUploadAdapter;
import lombok.RequiredArgsConstructor;

import java.io.File;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 上传service
 */
@RequiredArgsConstructor
public class UploadService {

    private final IUploadAdapter adapter;
    private final UploadConfig config;

    public MxResult upload(File file) throws Exception {
        return adapter.upload(file);
    }

    /**
     * 本地文件展示
     */
    public File getLocalFile(String type, String subType, String year, String month, String day,
                             String hash, String ext) {
        String filePath = StrUtil.format("{}/{}/{}/{}/{}/{}.{}", type, subType, year, month, day, hash, ext);
        return new File(config.getLocal().getFileStoragePath(), filePath);
    }
}
