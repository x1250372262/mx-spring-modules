package com.mx.spring.face.core;

/**
 * 人脸朝向（用于录入引导判断正视/侧面）
 * <p>
 * 注意：LEFT / RIGHT 的左右语义基于<b>人脸自身</b>的朝向，
 * 与 OpenCV 关键点的坐标符号约定有关，已按"用户自身朝向"标定，详见 {@link FacePose#getYawRatio()}。
 *
 * @author mengxiang
 */
public enum PoseDirection {

    /**
     * 正视摄像头
     */
    FRONT,

    /**
     * 向左偏转
     */
    LEFT,

    /**
     * 向右偏转
     */
    RIGHT

}
