package com.mx.spring.workrobot.bean;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/10/16.
 * @description: 图片消息内容对象
 */
@Data
public class WechatImage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 图片内容的base64编码
     */
    private String base64;

    /**
     * 图片内容的md5值
     */
    private String md5;
}
