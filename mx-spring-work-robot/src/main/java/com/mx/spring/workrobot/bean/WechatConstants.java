package com.mx.spring.workrobot.bean;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 企业微信机器人相关常量。原先放在消息体类中的 {@code @all} 收敛到这里。
 */
public final class WechatConstants {

    /**
     * @所有人 标识，用于文本消息的 mentioned_list / mentioned_mobile_list
     */
    public static final String ALL = "@all";

    private WechatConstants() {
    }
}
