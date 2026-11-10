package com.mx.spring.workrobot.message;

import com.mx.spring.workrobot.bean.WechatFile;

/**
 * @Author: mengxiang.
 * @Date 2026/11/10.
 * @Description: 文件消息
 */
public class FileMessage implements IWechatMessage {

    private static final String MSGTYPE = "file";

    private final WechatFile file;

    public FileMessage(WechatFile file) {
        this.file = file;
    }

    /**
     * 文件消息
     *
     * @param mediaId 文件的media_id，通过文件上传接口获取
     */
    public static FileMessage of(String mediaId) {
        WechatFile file = new WechatFile();
        file.setMediaId(mediaId);
        return new FileMessage(file);
    }

    @Override
    public String msgtype() {
        return MSGTYPE;
    }

    @Override
    public Object payload() {
        return file;
    }
}
