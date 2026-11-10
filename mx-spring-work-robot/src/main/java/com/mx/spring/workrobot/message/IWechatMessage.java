package com.mx.spring.workrobot.message;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 企业微信机器人消息统一接口。
 * <p>
 * 每种消息类型各有一个实现类，替代原来把 8 种消息体堆在一个类里的设计。发送时依据
 * {@link #msgtype()} 与 {@link #payload()} 组装官方要求的信封格式：
 * </p>
 * <pre>
 * { "msgtype": "text", "text": { ...payload... } }
 * </pre>
 * 企业微信的规律是 <b>payload 的 key 恒等于 msgtype 的值</b>（如 {@code markdown_v2}、
 * {@code template_card}），因此信封可直接由这两个方法生成。
 */
public interface IWechatMessage {

    /**
     * 消息类型，同时作为 payload 在 JSON 中的字段名（如 text、image、template_card）
     */
    String msgtype();

    /**
     * 消息内容体，序列化后作为信封中 key = {@link #msgtype()} 的值
     */
    Object payload();
}
