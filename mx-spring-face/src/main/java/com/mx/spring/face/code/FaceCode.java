package com.mx.spring.face.code;

import com.mx.spring.dev.code.ICode;

/**
 * 人脸识别错误码
 *
 * @author mengxiang
 */
public enum FaceCode implements ICode {

    /**
     * 模型文件不存在
     */
    MODEL_NOT_FOUND("FACE01", "MX.CODE.FACE.MODEL_NOT_FOUND", "人脸模型文件不存在"),

    /**
     * 图片为空或无法解码
     */
    INVALID_IMAGE("FACE02", "MX.CODE.FACE.INVALID_IMAGE", "图片为空或无法解码"),

    /**
     * 未检测到人脸
     */
    NO_FACE_DETECTED("FACE03", "MX.CODE.FACE.NO_FACE_DETECTED", "未检测到人脸"),

    /**
     * 检测到多张人脸
     */
    MULTIPLE_FACES_DETECTED("FACE04", "MX.CODE.FACE.MULTIPLE_FACES_DETECTED", "检测到多张人脸"),

    /**
     * 特征维度不一致
     */
    FEATURE_DIM_MISMATCH("FACE05", "MX.CODE.FACE.FEATURE_DIM_MISMATCH", "人脸特征维度不一致"),

    /**
     * 引擎繁忙，获取实例超时
     */
    ENGINE_BUSY("FACE06", "MX.CODE.FACE.ENGINE_BUSY", "人脸识别引擎繁忙，请稍后重试"),

    /**
     * 引擎运行异常
     */
    ENGINE_ERROR("FACE07", "MX.CODE.FACE.ENGINE_ERROR", "人脸识别引擎运行异常");

    private final String code;
    private final String i18nKey;
    private final String msg;

    FaceCode(String code, String i18nKey, String msg) {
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
