package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatTemplateCard;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 模板卡片消息
 */
public class TemplateCardMessage implements IWechatMessage {

    private static final String MSGTYPE = "template_card";

    private final WechatTemplateCard templateCard;

    public TemplateCardMessage(WechatTemplateCard templateCard) {
        this.templateCard = templateCard;
    }

    public static TemplateCardMessage of(WechatTemplateCard templateCard) {
        return new TemplateCardMessage(templateCard);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return templateCard;
    }
}
