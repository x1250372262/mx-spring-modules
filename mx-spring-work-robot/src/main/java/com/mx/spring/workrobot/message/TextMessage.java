package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatText;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 文本消息
 */
public class TextMessage implements IWechatMessage {

    private static final String MSGTYPE = "text";

    private final WechatText text;

    public TextMessage(WechatText text) {
        this.text = text;
    }

    /**
     * 构建文本消息
     *
     * @param content 文本内容
     */
    public static TextMessage of(String content) {
        WechatText text = new WechatText();
        text.setContent(content);
        return new TextMessage(text);
    }

    /**
     * 构建文本消息 - 支持@功能
     * <p>
     * mentionedList: 通过userid@群成员，传"@all"表示@所有人
     * mentionedMobileList: 通过手机号@群成员，传"@all"表示@所有人
     * 两者可以单独使用（另一个传null），也可以同时使用
     * </p>
     *
     * @param content             文本内容
     * @param mentionedList       userid列表，如 Arrays.asList("wangqing", "@all")，可为null
     * @param mentionedMobileList 手机号列表，如 Arrays.asList("13800001111", "@all")，可为null
     */
    public static TextMessage of(String content, List<String> mentionedList, List<String> mentionedMobileList) {
        WechatText text = new WechatText();
        text.setContent(content);
        text.setMentionedList(mentionedList);
        text.setMentionedMobileList(mentionedMobileList);
        return new TextMessage(text);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return text;
    }
}
