package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

/**
 * @Author: mengxiang.
 * @Date 2026/12/7.
 * @Time: 16:38.
 * @Description:
 */
@Data
@Builder
public class FaceLivenessFrame {

    /**
     * 帧序号，从 0 开始，对应前端上传数组的下标
     */
    private int index;

    /**
     * 这一帧是否检测到人脸
     */
    private boolean faceFound;

    /**
     * 原始图片字节，用于最终提特征；没有脸时为 null
     */
    private byte[] image;

    /**
     * 人脸框（含关键点）
     */
    private FaceBox box;

    /**
     * 偏航比：正脸接近 0，越侧越大
     */
    private float yawRatio;

    /**
     * 两眼连线的倾斜角（度，取绝对值）：正脸接近 0，歪头变大
     */
    private float eyeTilt;

    /**
     * 检测置信度，用于在多个回正帧里挑最稳的一帧
     */
    private float detectScore;

    /**
     * 构造一个"没检测到脸"的帧
     */
    public static FaceLivenessFrame miss(int index) {
        return FaceLivenessFrame.builder().index(index).faceFound(false).build();
    }

}
