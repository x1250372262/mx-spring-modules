package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

/**
 * 人脸检测结果
 * <p>
 * 全部使用基本类型，避免业务层接触 org.opencv 类型
 *
 * @author mengxiang
 */
@Data
@Builder
public class FaceBox {

    /**
     * 人脸框左上角 x
     */
    private float x;

    /**
     * 人脸框左上角 y
     */
    private float y;

    /**
     * 人脸框宽
     */
    private float width;

    /**
     * 人脸框高
     */
    private float height;

    /**
     * 检测置信度
     */
    private float score;

    /**
     * 5 个关键点
     */
    private FaceLandmarks landmarks;

    /**
     * 人脸框面积
     */
    public float area() {
        return Math.max(0f, width) * Math.max(0f, height);
    }

    /**
     * 人脸框宽度占整图宽度的比例，用于质量校验
     *
     * @param imageWidth 整图宽度
     */
    public float widthRatio(int imageWidth) {
        if (imageWidth <= 0) {
            return 0f;
        }
        return width / imageWidth;
    }

}
