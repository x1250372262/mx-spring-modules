package com.mx.spring.upload.bean;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.InputStream;
import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 文件信息
 */
@Data
@AllArgsConstructor
public class FileInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String hash;
    private long fileSize;
    private String fileName;
    private String extName;
    private String type;
    private Upload upload;
    private String newFileName;
    private String resourcePath;
    private InputStream inputStream;
}
