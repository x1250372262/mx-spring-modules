package com.mx.spring.upload.adapter;

import com.mx.spring.dev.result.MxResult;

import java.io.File;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 文件上传接口
 */
public interface IUploadAdapter {
    MxResult upload(File file) throws Exception;
}
