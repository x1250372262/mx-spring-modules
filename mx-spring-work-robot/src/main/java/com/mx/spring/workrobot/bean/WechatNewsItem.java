package com.mx.spring.workrobot.bean;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 图文消息中单篇文章信息
 */
@Data
public class WechatNewsItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String title;
    private String description;
    private String url;
    private String picurl;
}
