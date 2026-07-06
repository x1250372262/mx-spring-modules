package com.mx.spring.upload.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 上传结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Upload implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String hash;
    private String name;
    private String extName;
    private String url;
    private String thumbUrl;
    private String resourcePath;
    private Long size;
    private String type;
    private boolean isNew;
    private Long createTime;
}
