package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatVoice;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 语音消息
 */
public class VoiceMessage implements IWechatMessage {

    private static final String MSGTYPE = "voice";

    private final WechatVoice voice;

    public VoiceMessage(WechatVoice voice) {
        this.voice = voice;
    }

    /**
     * 语音消息
     *
     * @param mediaId 语音文件的media_id，通过文件上传接口获取
     *                仅支持AMR格式，文件大小不超过2M，播放长度不超过60s
     */
    public static VoiceMessage of(String mediaId) {
        WechatVoice voice = new WechatVoice();
        voice.setMediaId(mediaId);
        return new VoiceMessage(voice);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return voice;
    }
}
