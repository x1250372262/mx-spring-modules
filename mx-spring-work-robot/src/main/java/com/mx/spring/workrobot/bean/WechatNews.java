package com.mx.spring.workrobot.bean;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 图文消息中的图文列表对象
 */
@Data
public class WechatNews implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<WechatNewsItem> articles;
}
