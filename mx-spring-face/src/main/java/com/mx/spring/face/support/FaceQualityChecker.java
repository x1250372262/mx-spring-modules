package com.mx.spring.face.support;

import com.mx.spring.face.config.FaceConfig;
import com.mx.spring.face.core.FaceBox;
import com.mx.spring.face.core.FaceQuality;
import com.mx.spring.face.core.QualityLevel;
import org.opencv.core.Mat;

/**
 * 人脸质量校验（无状态）
 * <p>
 * 全部基于 OpenCV 的通用图像算子（灰度、拉普拉斯、均值），<b>不依赖引擎实例</b>，
 * 因此既不走引擎池排队，也不受 {@code pool-size} 限制。
 * <p>
 * <b>清晰度先归一化再判定</b>：拉普拉斯方差本身对图像尺度极其敏感——同一张脸，
 * 原图（1080x1920）上算出来 26，长边 960 上 95，长边 480 上 282。若直接按原始像素计算，
 * 阈值就只在某个特定分辨率下成立，换个采集设备（或换个摄像头预览尺寸）结论就全变了。
 * <p>
 * 因此这里先把人脸区域统一缩放到 128x128 再算方差，把“尺度”这个变量消掉，
 * {@code min-blur-variance} 便是一个与分辨率、人脸占比都无关的绝对阈值。
 * <p>
 * {@code min-face-ratio} 则相反，它要求人脸在画面中占足够比例，本身带场景含义：
 * 录入端（近距离正对）和打卡端（可能远距离）的合理取值不同，建议两端分别配置。
 *
 * @author mengxiang
 */
public final class FaceQualityChecker {

    /**
     * 计算清晰度时人脸区域被归一化到的边长
     * <p>
     * 取 128 是精度与稳定性的折中：更小（如 96）会把细节提前抹掉，清晰与轻微模糊的
     * 分数区间被压缩；更大（如 160）则开始和“人脸本身有多大”挂钩，归一化就不彻底了。
     */
    private static final int BLUR_SAMPLE_SIZE = 128;

    private FaceQualityChecker() {
    }

    /**
     * 校验一张图里指定人脸的质量（内部负责解码与释放）
     *
     * @param image 图片字节
     * @param box   {@link com.mx.spring.face.core.IFaceEngine#detect(byte[])} 返回的人脸框
     * @param config 模块配置
     */
    public static FaceQuality check(byte[] image, FaceBox box, FaceConfig config) {
        Mat src = FaceImageUtil.decode(image, config.getMaxImagePixels());
        try {
            return check(src, box, config.getQuality());
        } finally {
            src.release();
        }
    }

    /**
     * 校验已解码图像中指定人脸的质量
     * <p>
     * 清晰度与亮度只在人脸区域上计算，避免背景干扰；{@code src} 由调用方负责释放。
     *
     * @param src    已解码的 BGR 图
     * @param box    人脸框（坐标基于 {@code src}）
     * @param config 质量校验配置
     */
    public static FaceQuality check(Mat src, FaceBox box, FaceConfig.Quality config) {
        Mat gray = null;
        Mat faceRoi = null;
        try {
            float faceRatio = box.widthRatio(src.cols());
            float detectScore = box.getScore();

            if (detectScore < config.getMinDetectScore()) {
                return FaceQuality.fail(QualityLevel.LOW_SCORE,
                        "检测置信度过低，请正对摄像头", 0f, 0f, faceRatio, detectScore);
            }
            if (faceRatio < config.getMinFaceRatio()) {
                return FaceQuality.fail(QualityLevel.TOO_SMALL,
                        "人脸过小，请靠近摄像头", 0f, 0f, faceRatio, detectScore);
            }

            gray = FaceImageUtil.toGray(src);
            faceRoi = FaceImageUtil.cropFace(gray, box);
            // 必须先归一化到固定尺寸再算，否则阈值会绑死在当前分辨率上
            float blurScore = FaceImageUtil.laplacianVarianceAtFixedSize(faceRoi, BLUR_SAMPLE_SIZE);
            float brightness = FaceImageUtil.meanBrightness(faceRoi);

            if (blurScore < config.getMinBlurVariance()) {
                return FaceQuality.fail(QualityLevel.BLUR, "图像模糊，请保持稳定",
                        blurScore, brightness, faceRatio, detectScore);
            }
            if (brightness < config.getMinBrightness()) {
                return FaceQuality.fail(QualityLevel.DARK, "光线过暗，请增加光照",
                        blurScore, brightness, faceRatio, detectScore);
            }
            if (brightness > config.getMaxBrightness()) {
                return FaceQuality.fail(QualityLevel.OVEREXPOSED, "曝光过度，请避开强光",
                        blurScore, brightness, faceRatio, detectScore);
            }
            return FaceQuality.ok(blurScore, brightness, faceRatio, detectScore);
        } finally {
            if (faceRoi != null) {
                faceRoi.release();
            }
            if (gray != null) {
                gray.release();
            }
        }
    }

}
