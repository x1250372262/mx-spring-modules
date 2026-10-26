package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

/**
 * 人脸质量校验结果
 *
 * @author mengxiang
 */
@Data
@Builder
public class FaceQuality {

    /**
     * 是否通过校验
     */
    private boolean pass;

    /**
     * 校验等级
     */
    private QualityLevel level;

    /**
     * 清晰度评分（拉普拉斯方差），越大越清晰
     * <p>
     * 口径：人脸区域先统一缩放到 128x128 再计算，因此与图片分辨率、人脸占比都无关，
     * 可直接与 {@code mx.face.quality.min-blur-variance} 比较。
     * <p>
     * 实测参考值：清晰手机自拍 259~556，明显发糊（高斯模糊 σ=2.5）降到 93~227。
     * 注意不要拿旧版本（直接在原始像素上计算）的数值来对比，两者量纲不同。
     */
    private float blurScore;

    /**
     * 平均亮度，取值 0-255
     */
    private float brightness;

    /**
     * 人脸框宽度 / 图片宽度
     */
    private float faceRatio;

    /**
     * 检测置信度
     */
    private float detectScore;

    /**
     * 人眼可读的提示信息（可直接用于前端展示）
     */
    private String message;

    /**
     * 构造通过结果
     */
    public static FaceQuality ok(float blurScore, float brightness, float faceRatio, float detectScore) {
        return FaceQuality.builder()
                .pass(true)
                .level(QualityLevel.OK)
                .blurScore(blurScore)
                .brightness(brightness)
                .faceRatio(faceRatio)
                .detectScore(detectScore)
                .message("校验通过")
                .build();
    }

    /**
     * 构造失败结果
     */
    public static FaceQuality fail(QualityLevel level, String message) {
        return FaceQuality.builder()
                .pass(false)
                .level(level)
                .message(message)
                .build();
    }

    /**
     * 构造失败结果，并带上已算出的指标
     */
    public static FaceQuality fail(QualityLevel level, String message, float blurScore, float brightness,
                                   float faceRatio, float detectScore) {
        return FaceQuality.builder()
                .pass(false)
                .level(level)
                .message(message)
                .blurScore(blurScore)
                .brightness(brightness)
                .faceRatio(faceRatio)
                .detectScore(detectScore)
                .build();
    }

}
