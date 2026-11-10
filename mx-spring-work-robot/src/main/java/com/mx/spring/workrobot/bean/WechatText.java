package com.mx.spring.workrobot.bean;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 文本消息内容对象
 */
@Data
public class WechatText implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String content;

    @JsonProperty("mentioned_list")
    private List<String> mentionedList;

    @JsonProperty("mentioned_mobile_list")
    private List<String> mentionedMobileList;
}
