package com.mx.spring.face.core.impl;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.config.FaceConfig;
import com.mx.spring.face.core.FaceAnalysis;
import com.mx.spring.face.core.FaceBox;
import com.mx.spring.face.core.FaceFeature;
import com.mx.spring.face.core.FaceLandmarks;
import com.mx.spring.face.core.FacePose;
import com.mx.spring.face.core.FaceQuality;
import com.mx.spring.face.core.IFaceEngine;
import com.mx.spring.face.core.MatchResult;
import com.mx.spring.face.core.QualityLevel;
import com.mx.spring.face.exception.FaceException;
import com.mx.spring.face.support.FaceImageUtil;
import com.mx.spring.face.support.FaceMatcher;
import com.mx.spring.face.support.FaceModelResolver;
import com.mx.spring.face.support.FacePoseCalculator;
import com.mx.spring.face.support.FaceQualityChecker;
import com.mx.spring.face.support.FaceSimilarity;
import com.mx.spring.face.support.OpenCvNativeLoader;
import lombok.extern.slf4j.Slf4j;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.objdetect.FaceDetectorYN;
import org.opencv.objdetect.FaceRecognizerSF;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * 基于 OpenCV（YuNet + SFace）的人脸识别引擎实现
 * <p>
 * 许可证：OpenCV Apache 2.0 / YuNet MIT / SFace Apache 2.0，全链路可商用。
 * <p>
 * <b>非线程安全</b>：{@link FaceDetectorYN} 与 {@link FaceRecognizerSF} 均不支持并发，
 * 请通过 {@code FaceEnginePool} 使用本类。
 *
 * @author mengxiang
 */
@Slf4j
public class OpenCvFaceEngine implements IFaceEngine, AutoCloseable {

    /**
     * YuNet 每张人脸的输出列数：x, y, w, h + 5 个关键点(x,y) + score
     */
    private static final int FACE_ROW_SIZE = 15;

    /**
     * 5 个关键点在行内的起始下标（x, y, w, h 之后）
     */
    private static final int LANDMARK_OFFSET = 4;

    /**
     * 创建检测器时占位用的输入边长
     * <p>
     * {@code FaceDetectorYN.create} 必须带一个 inputSize，但真正的值在每次 {@code detectInMat}
     * 里由 {@code setInputSize()} 按图片实际尺寸重新设一遍。这里只是让创建调用能通过，
     * 不参与任何计算，因此无需暴露成配置项。
     */
    private static final int PLACEHOLDER_INPUT_SIZE = 320;

    private final FaceConfig config;

    private final FaceDetectorYN detector;

    private final FaceRecognizerSF recognizer;

    public OpenCvFaceEngine(FaceConfig config) {
        OpenCvNativeLoader.ensureLoaded();
        this.config = config;
        FaceConfig.Detector d = config.getDetector();
        // 未配置时使用模块内置模型，已配置则用配置的路径
        String detectorPath = FaceModelResolver.resolveDetector(d.getModel());
        String recognizerPath = FaceModelResolver.resolveRecognizer(config.getRecognizer().getModel());
        try {
            this.detector = FaceDetectorYN.create(
                    detectorPath,
                    "",
                    new Size(PLACEHOLDER_INPUT_SIZE, PLACEHOLDER_INPUT_SIZE),
                    d.getScoreThreshold(),
                    d.getNmsThreshold(),
                    d.getTopK());
        } catch (Exception e) {
            throw new FaceException(FaceCode.MODEL_NOT_FOUND, "YuNet 检测模型加载失败: " + detectorPath, e);
        }
        try {
            this.recognizer = FaceRecognizerSF.create(recognizerPath, "");
        } catch (Exception e) {
            throw new FaceException(FaceCode.MODEL_NOT_FOUND,
                    "SFace 特征模型加载失败: " + recognizerPath, e);
        }
        log.info("人脸识别引擎初始化完成，detector={}, recognizer={}", detectorPath, recognizerPath);
    }

    // ------------------------------------------------------------------ 检测

    @Override
    public List<FaceBox> detect(byte[] image) {
        Mat src = FaceImageUtil.decode(image, config.getMaxImagePixels());
        try {
            return detectInMat(src);
        } finally {
            src.release();
        }
    }

    /**
     * 在已解码的 Mat 上做检测，按面积从大到小排序
     * <p>
     * 超过 {@code mx.face.detector.max-side} 的大图会先等比缩小再检测，检出的人脸框与关键点
     * 随后按同一比例<b>还原回原图坐标系</b>，对调用方完全透明。
     * 未超过上限时不做任何拷贝，直接在原图上跑，不产生额外开销。
     */
    private List<FaceBox> detectInMat(Mat src) {
        Mat scaled = FaceImageUtil.resizeIfLarger(src, config.getDetector().getMaxSide());
        Mat input = scaled == null ? src : scaled;
        Mat faces = new Mat();
        try {
            // 还原比例以宽度为准：resize 后宽高各自取整，用宽度比能保证框和关键点落在同一坐标系
            double scale = scaled == null ? 1.0D : (double) src.cols() / scaled.cols();
            detector.setInputSize(input.size());
            // 注意：detect() 的返回值不是人脸数量（实测恒为 1，无人脸时也是 1），
            // 真实数量只能取 faces.rows()。用返回值会导致无人脸时崩溃、多人脸时丢人。
            detector.detect(input, faces);
            List<FaceBox> result = new ArrayList<>();
            int count = faces.rows();
            if (count <= 0) {
                return result;
            }
            float[] row = new float[FACE_ROW_SIZE];
            for (int i = 0; i < count; i++) {
                faces.get(i, 0, row);
                result.add(FaceImageUtil.rescaleBox(toFaceBox(row), scale));
            }
            result.sort(Comparator.comparingDouble(FaceBox::area).reversed());
            return result;
        } finally {
            faces.release();
            if (scaled != null) {
                scaled.release();
            }
        }
    }

    private FaceBox toFaceBox(float[] row) {
        int o = LANDMARK_OFFSET;
        FaceLandmarks landmarks = FaceLandmarks.builder()
                .rightEyeX(row[o]).rightEyeY(row[o + 1])
                .leftEyeX(row[o + 2]).leftEyeY(row[o + 3])
                .noseX(row[o + 4]).noseY(row[o + 5])
                .rightMouthX(row[o + 6]).rightMouthY(row[o + 7])
                .leftMouthX(row[o + 8]).leftMouthY(row[o + 9])
                .build();
        return FaceBox.builder()
                .x(row[0]).y(row[1]).width(row[2]).height(row[3])
                .landmarks(landmarks)
                .score(row[FACE_ROW_SIZE - 1])
                .build();
    }

    // ------------------------------------------------------------------ 特征

    @Override
    public FaceFeature feature(byte[] image) {
        Mat src = FaceImageUtil.decode(image, config.getMaxImagePixels());
        try {
            List<FaceBox> boxes = detectInMat(src);
            if (boxes.isEmpty()) {
                throw new FaceException(FaceCode.NO_FACE_DETECTED);
            }
            // 多脸不放过：画面里多一张脸就可能挑错人，宁可让调用方重新拍，也不能静默取最大的
            if (boxes.size() > 1 && config.isStrictSingleFace()) {
                throw new FaceException(FaceCode.MULTIPLE_FACES_DETECTED,
                        "画面中检测到 " + boxes.size() + " 张人脸，请确保只有一人");
            }
            return featureInMat(src, boxes.get(0));
        } finally {
            src.release();
        }
    }

    @Override
    public FaceFeature feature(byte[] image, FaceBox box) {
        // 调用方显式指定了要哪张脸，多脸拦截在这里不适用
        Mat src = FaceImageUtil.decode(image, config.getMaxImagePixels());
        try {
            return featureInMat(src, box);
        } finally {
            src.release();
        }
    }

    // ------------------------------------------------------------------ 分析

    /**
     * 一次解码 + 一次检测，拿下每张脸的框、质量、姿态
     * <p>
     * 与"detect 一次 + 对每张脸 checkQuality 一次"相比，少 N 次原图解码（解码是毫秒级操作）。
     * 质量校验在<b>原图</b>上做，因此清晰度、亮度阈值的语义与单张校验完全一致。
     */
    @Override
    public FaceAnalysis analyze(byte[] image) {
        Mat src = FaceImageUtil.decode(image, config.getMaxImagePixels());
        try {
            List<FaceBox> boxes = detectInMat(src);
            if (boxes.isEmpty()) {
                return FaceAnalysis.empty();
            }
            List<FaceAnalysis.FaceDetail> details = new ArrayList<>(boxes.size());
            for (FaceBox box : boxes) {
                FaceQuality quality = FaceQualityChecker.check(src, box, config.getQuality());
                FacePose pose = box.getLandmarks() == null
                        ? null
                        : FacePoseCalculator.estimate(box, config.getPose());
                details.add(FaceAnalysis.FaceDetail.builder()
                        .box(box)
                        .quality(quality)
                        .pose(pose)
                        .build());
            }
            return new FaceAnalysis(details);
        } finally {
            src.release();
        }
    }

    /**
     * 整图级质量校验：把"没人脸""多张脸"也当作不通过的原因返回
     */
    @Override
    public FaceQuality checkQuality(byte[] image) {
        Mat src = FaceImageUtil.decode(image, config.getMaxImagePixels());
        try {
            List<FaceBox> boxes = detectInMat(src);
            if (boxes.isEmpty()) {
                return FaceQuality.fail(QualityLevel.NO_FACE, "未检测到人脸，请正对摄像头");
            }
            if (boxes.size() > 1) {
                return FaceQuality.fail(QualityLevel.MULTI_FACE, "画面中有多张人脸，请确保只有一人");
            }
            return FaceQualityChecker.check(src, boxes.get(0), config.getQuality());
        } finally {
            src.release();
        }
    }

    /**
     * 对齐并提取特征
     */
    private FaceFeature featureInMat(Mat src, FaceBox box) {
        // 注意：alignCrop 需要 YuNet 原始的 1x15 检测行（x, y, w, h + 5 个关键点 + score），
        // 它内部按 face_mat.at<float>(0, 4 + 2 * i) 读关键点。只传 1x4 的矩形会让它越界读
        // 相邻内存当关键点，拟合出退化变换，对齐结果是一片纯色，特征随之在进程间随机漂移。
        Mat boxMat = new Mat(1, FACE_ROW_SIZE, CvType.CV_32F);
        Mat aligned = new Mat();
        Mat featureMat = new Mat();
        try {
            boxMat.put(0, 0, toRowArray(box));
            recognizer.alignCrop(src, boxMat, aligned);
            recognizer.feature(aligned, featureMat);
            float[] data = new float[featureMat.cols()];
            featureMat.get(0, 0, data);
            // 这里 data 是刚 new 的数组，直接用 builder 装配，避免走 of() 再拷贝一次
            return FaceFeature.builder().data(data).build();
        } finally {
            boxMat.release();
            aligned.release();
            featureMat.release();
        }
    }

    /**
     * 把 {@link FaceBox} 还原成 YuNet 原始的 1x15 检测行，顺序与 {@link #toFaceBox} 相反
     */
    private float[] toRowArray(FaceBox box) {
        FaceLandmarks lm = box.getLandmarks();
        if (lm == null) {
            throw new FaceException(FaceCode.ENGINE_ERROR, "人脸框缺少关键点，无法对齐提取特征");
        }
        int o = LANDMARK_OFFSET;
        float[] row = new float[FACE_ROW_SIZE];
        row[0] = box.getX();
        row[1] = box.getY();
        row[2] = box.getWidth();
        row[3] = box.getHeight();
        row[o] = lm.getRightEyeX();
        row[o + 1] = lm.getRightEyeY();
        row[o + 2] = lm.getLeftEyeX();
        row[o + 3] = lm.getLeftEyeY();
        row[o + 4] = lm.getNoseX();
        row[o + 5] = lm.getNoseY();
        row[o + 6] = lm.getRightMouthX();
        row[o + 7] = lm.getRightMouthY();
        row[o + 8] = lm.getLeftMouthX();
        row[o + 9] = lm.getLeftMouthY();
        row[FACE_ROW_SIZE - 1] = box.getScore();
        return row;
    }

    // ------------------------------------------------------------------ 比对

    /**
     * 计算两个特征的余弦相似度
     * <p>
     * 走纯 Java 的 {@link FaceSimilarity}（与 OpenCV 的 {@code FR_COSINE} 数学等价），
     * 省掉每次比对两次 Mat 分配 + 一次 JNI 的开销。
     */
    @Override
    public double compare(FaceFeature a, FaceFeature b) {
        return FaceSimilarity.cosine(a, b);
    }

    /**
     * 1:N 匹配
     * <p>
     * 具体逻辑见 {@link FaceMatcher}：纯 Java 余弦 + 双门限，不占引擎实例。
     */
    @Override
    public MatchResult match(FaceFeature probe, Collection<FaceFeature> gallery) {
        return FaceMatcher.match(probe, gallery, config.getRecognizer());
    }

    // -------------------------------------------------------------- 质量校验

    @Override
    public FaceQuality checkQuality(byte[] image, FaceBox box) {
        // 无状态计算，不占用引擎实例，并发时不会排队
        return FaceQualityChecker.check(image, box, config);
    }

    // ------------------------------------------------------------------ 姿态

    @Override
    public FacePose estimatePose(FaceBox box) {
        // 纯几何推算，不需要引擎实例，也不碰 OpenCV
        return FacePoseCalculator.estimate(box, config.getPose());
    }

    // ------------------------------------------------------------------ 释放

    @Override
    public void close() {
        // FaceDetectorYN / FaceRecognizerSF 未提供显式释放接口（不继承 Algorithm，仅有 finalize），
        // 原生内存随对象被回收时释放。引擎在启动时创建、随应用存活，无需也无法在此主动释放。
        log.debug("人脸识别引擎已关闭");
    }

}
