package com.mx.spring.workrobot.code;

import com.mx.spring.dev.code.ICode;

/**
 * @Author: mengxiang.
 * @Date 2026/10/29.
 * @description: 企业微信机器人错误码。
 * <p>
 * 这些是本模块本地/业务侧的错误码；当企业微信接口正常返回但 errcode 非 0 时，
 * 会直接把企业微信的原始 errcode 作为 {@code MxResult} 的 code 透出，便于排查协议错误。
 * </p>
 */
public enum WorkRobotCode implements ICode {

    /**
     * 机器人未配置 / 不存在
     */
    ROBOT_NOT_CONFIGURED("WR0001", "MX.CODE.WORK_ROBOT.ROBOT_NOT_CONFIGURED", "机器人不存在或未配置 webhook-url"),
    /**
     * 发送频率超限
     */
    RATE_LIMIT_EXCEEDED("WR0002", "MX.CODE.WORK_ROBOT.RATE_LIMIT_EXCEEDED", "发送频率超限，请稍后再试"),
    /**
     * 内容为空
     */
    CONTENT_EMPTY("WR0003", "MX.CODE.WORK_ROBOT.CONTENT_EMPTY", "内容不能为空"),
    /**
     * 内容超长
     */
    CONTENT_TOO_LONG("WR0004", "MX.CODE.WORK_ROBOT.CONTENT_TOO_LONG", "内容长度超过企业微信限制"),
    /**
     * 图文消息为空
     */
    NEWS_EMPTY("WR0005", "MX.CODE.WORK_ROBOT.NEWS_EMPTY", "图文消息至少包含1条"),
    /**
     * 图文消息条数超限
     */
    NEWS_TOO_MANY("WR0006", "MX.CODE.WORK_ROBOT.NEWS_TOO_MANY", "图文消息最多8条"),
    /**
     * 图片文件不存在
     */
    IMAGE_EMPTY("WR0007", "MX.CODE.WORK_ROBOT.IMAGE_EMPTY", "图片文件不存在"),
    /**
     * 图片文件过大
     */
    IMAGE_TOO_LARGE("WR0008", "MX.CODE.WORK_ROBOT.IMAGE_TOO_LARGE", "图片文件大小不能超过2MB"),
    /**
     * media_id 为空
     */
    MEDIA_ID_EMPTY("WR0009", "MX.CODE.WORK_ROBOT.MEDIA_ID_EMPTY", "media_id 不能为空"),
    /**
     * 模板卡片为空
     */
    TEMPLATE_CARD_EMPTY("WR0010", "MX.CODE.WORK_ROBOT.TEMPLATE_CARD_EMPTY", "模板卡片不能为空"),
    /**
     * 上传文件不存在
     */
    FILE_EMPTY("WR0011", "MX.CODE.WORK_ROBOT.FILE_EMPTY", "上传文件不存在"),
    /**
     * 上传文件过小
     */
    FILE_TOO_SMALL("WR0012", "MX.CODE.WORK_ROBOT.FILE_TOO_SMALL", "文件大小必须大于5字节"),
    /**
     * 上传文件过大
     */
    FILE_TOO_LARGE("WR0013", "MX.CODE.WORK_ROBOT.FILE_TOO_LARGE", "文件大小不能超过20MB"),
    /**
     * 语音文件过大
     */
    VOICE_TOO_LARGE("WR0014", "MX.CODE.WORK_ROBOT.VOICE_TOO_LARGE", "语音文件大小不能超过2MB"),
    /**
     * 语音文件格式错误
     */
    VOICE_NOT_AMR("WR0015", "MX.CODE.WORK_ROBOT.VOICE_NOT_AMR", "语音文件仅支持AMR格式"),
    /**
     * 请求企业微信失败（网络异常 / 响应为空 / 解析失败等）
     */
    REQUEST_ERROR("WR0016", "MX.CODE.WORK_ROBOT.REQUEST_ERROR", "请求企业微信接口失败");


    private final String code;
    private final String i18nKey;
    private final String msg;

    WorkRobotCode(String code, String i18nKey, String msg) {
        this.code = code;
        this.i18nKey = i18nKey;
        this.msg = msg;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String i18nKey() {
        return i18nKey;
    }

    @Override
    public String msg() {
        return msg;
    }
}
