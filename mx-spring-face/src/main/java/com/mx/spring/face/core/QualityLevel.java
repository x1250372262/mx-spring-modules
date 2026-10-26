package com.mx.spring.face.core;

/**
 * 人脸质量校验等级
 *
 * @author mengxiang
 */
public enum QualityLevel {

    /**
     * 通过
     */
    OK,

    /**
     * 未检测到人脸
     */
    NO_FACE,

    /**
     * 检测到多张人脸
     */
    MULTI_FACE,

    /**
     * 人脸过小（离摄像头太远）
     */
    TOO_SMALL,

    /**
     * 图像模糊
     */
    BLUR,

    /**
     * 光线过暗
     */
    DARK,

    /**
     * 曝光过度
     */
    OVEREXPOSED,

    /**
     * 检测置信度过低
     */
    LOW_SCORE

}
