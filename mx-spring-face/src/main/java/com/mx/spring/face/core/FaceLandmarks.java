package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

/**
 * 人脸 5 个关键点（YuNet 检测输出）
 * <p>
 * 顺序固定为：右眼、左眼、鼻尖、右嘴角、左嘴角
 *
 * @author mengxiang
 */
@Data
@Builder
public class FaceLandmarks {

    /**
     * 右眼 x
     */
    private float rightEyeX;

    /**
     * 右眼 y
     */
    private float rightEyeY;

    /**
     * 左眼 x
     */
    private float leftEyeX;

    /**
     * 左眼 y
     */
    private float leftEyeY;

    /**
     * 鼻尖 x
     */
    private float noseX;

    /**
     * 鼻尖 y
     */
    private float noseY;

    /**
     * 右嘴角 x
     */
    private float rightMouthX;

    /**
     * 右嘴角 y
     */
    private float rightMouthY;

    /**
     * 左嘴角 x
     */
    private float leftMouthX;

    /**
     * 左嘴角 y
     */
    private float leftMouthY;

    /**
     * 两眼中点 x（对齐与姿态计算用）
     */
    public float eyeCenterX() {
        return (leftEyeX + rightEyeX) / 2f;
    }

    /**
     * 眼距（水平方向绝对值），用于归一化。可能为 0，调用方需自行兜底
     */
    public float eyeDistance() {
        return Math.abs(leftEyeX - rightEyeX);
    }

}
