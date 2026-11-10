package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatMarkdown;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: Markdown 消息
 */
public class MarkdownMessage implements IWechatMessage {

    private static final String MSGTYPE = "markdown";

    private final WechatMarkdown markdown;

    public MarkdownMessage(WechatMarkdown markdown) {
        this.markdown = markdown;
    }

    public static MarkdownMessage of(String content) {
        WechatMarkdown markdown = new WechatMarkdown();
        markdown.setContent(content);
        return new MarkdownMessage(markdown);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return markdown;
    }
}
