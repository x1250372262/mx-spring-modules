package com.mx.spring.workrobot.bean;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 企业微信机器人消息体
 */
@Data
public class WechatWorkRobotMessage implements Serializable {

    public static final String TYPE_TEXT = "text";
    public static final String TYPE_NEWS = "news";
    public static final String ALL = "@all";
    @Serial
    private static final long serialVersionUID = 1L;
    private String msgtype;
    private WechatText text;
    private WechatNews news;

    /**
     * 图文消息 - 多条
     */
    public static WechatWorkRobotMessage buildNewsMessage(List<WechatNewsItem> items) {
        WechatWorkRobotMessage msg = new WechatWorkRobotMessage();
        msg.setMsgtype(TYPE_NEWS);
        WechatNews news = new WechatNews();
        news.setArticles(items);
        msg.setNews(news);
        return msg;
    }

    /**
     * 图文消息 - 单条
     */
    public static WechatWorkRobotMessage buildNewsMessage(WechatNewsItem item) {
        List<WechatNewsItem> list = new ArrayList<>();
        list.add(item);
        return buildNewsMessage(list);
    }

    /**
     * 文本消息 - 不 @所有人
     */
    public static WechatWorkRobotMessage buildText(String content) {
        return buildText(content, false);
    }

    /**
     * 文本消息 - 可选是否 @所有人
     */
    public static WechatWorkRobotMessage buildText(String content, boolean atAll) {
        WechatWorkRobotMessage msg = new WechatWorkRobotMessage();
        msg.setMsgtype(TYPE_TEXT);
        WechatText text = new WechatText();
        text.setContent(content);
        if (atAll) {
            List<String> mentionedList = text.getMentionedList();
            if (mentionedList == null) {
                mentionedList = new ArrayList<>();
            }
            mentionedList.add(ALL);
            text.setMentionedList(mentionedList);
        }
        msg.setText(text);
        return msg;
    }
}
