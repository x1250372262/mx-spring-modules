package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatNews;
import com.mx.spring.workrobot.bean.WechatNewsItem;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 图文消息
 */
public class NewsMessage implements IWechatMessage {

    private static final String MSGTYPE = "news";

    private final WechatNews news;

    public NewsMessage(WechatNews news) {
        this.news = news;
    }

    /**
     * 图文消息 - 多条
     */
    public static NewsMessage of(List<WechatNewsItem> items) {
        WechatNews news = new WechatNews();
        news.setArticles(items);
        return new NewsMessage(news);
    }

    /**
     * 图文消息 - 单条
     */
    public static NewsMessage of(WechatNewsItem item) {
        List<WechatNewsItem> list = new ArrayList<>();
        list.add(item);
        return of(list);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return news;
    }
}
