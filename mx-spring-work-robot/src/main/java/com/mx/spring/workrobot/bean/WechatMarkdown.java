package com.mx.spring.workrobot.bean;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/10/16.
 * @description: Markdown消息内容对象
 */
@Data
public class WechatMarkdown implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String content;
}
