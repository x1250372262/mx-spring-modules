package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatMarkdownV2;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: Markdown V2 消息 - 支持更丰富的Markdown语法
 * 注意：不支持字体颜色和@群成员语法，客户端4.1.36版本以下显示为纯文本
 */
public class MarkdownV2Message implements IWechatMessage {

    private static final String MSGTYPE = "markdown_v2";

    private final WechatMarkdownV2 markdownV2;

    public MarkdownV2Message(WechatMarkdownV2 markdownV2) {
        this.markdownV2 = markdownV2;
    }

    public static MarkdownV2Message of(String content) {
        WechatMarkdownV2 markdownV2 = new WechatMarkdownV2();
        markdownV2.setContent(content);
        return new MarkdownV2Message(markdownV2);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return markdownV2;
    }
}
