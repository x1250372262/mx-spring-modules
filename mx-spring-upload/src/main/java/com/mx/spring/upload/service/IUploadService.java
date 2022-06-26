package com.mx.spring.upload.service;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.upload.bean.Upload;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author: mengxiang.
 * @create: 2021-09-23 13:49
 * @Description:
 */
public interface IUploadService {

    /**
     * 上传文件
     *
     * @param file
     * @return
     * @throws MxException
     */
    MxResult<Upload> upload(MultipartFile file) throws MxException;

}
