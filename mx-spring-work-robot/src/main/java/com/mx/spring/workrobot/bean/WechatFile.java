package com.mx.spring.workrobot.bean;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/10/16.
 * @description: 文件消息内容对象
 */
@Data
public class WechatFile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 文件的media_id，通过文件上传接口获取
     */
    @JsonProperty("media_id")
    private String mediaId;
}
