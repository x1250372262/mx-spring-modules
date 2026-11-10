package com.mx.spring.workrobot.bean;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/10/16.
 * @description: 语音消息内容对象
 */
@Data
public class WechatVoice implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 语音文件的media_id，通过文件上传接口获取
     * 仅支持AMR格式，文件大小不超过2M，播放长度不超过60s
     */
    @JsonProperty("media_id")
    private String mediaId;
}
