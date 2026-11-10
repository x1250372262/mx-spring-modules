package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatImage;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 图片消息
 */
public class ImageMessage implements IWechatMessage {

    private static final String MSGTYPE = "image";

    private final WechatImage image;

    public ImageMessage(WechatImage image) {
        this.image = image;
    }

    /**
     * 图片消息
     *
     * @param base64 图片内容的base64编码
     * @param md5    图片内容的md5值
     */
    public static ImageMessage of(String base64, String md5) {
        WechatImage image = new WechatImage();
        image.setBase64(base64);
        image.setMd5(md5);
        return new ImageMessage(image);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return image;
    }
}
