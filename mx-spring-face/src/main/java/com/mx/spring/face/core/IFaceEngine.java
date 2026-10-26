package com.mx.spring.face.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 人脸识别引擎
 * <p>
 * 能力范围：人脸检测、特征提取、特征比对、质量校验、姿态判定。
 * <p>
 * 全部以 {@code byte[]}（图片原始字节，如 JPEG/PNG）为输入，业务层无需接触 OpenCV 类型。
 * <p>
 * <b>线程安全</b>：实现类本身不保证线程安全，请通过 {@code FaceEnginePool} 使用。
 * <p>
 * <b>能力边界</b>：本接口只解决"这张脸是不是同一个人"，<b>不具备活体检测能力</b>，
 * 无法区分真人与照片、屏幕翻拍、视频回放；需要防伪请在业务层叠加活体方案。
 *
 * @author mengxiang
 */
public interface IFaceEngine {

    /**
     * 检测图片中的所有人脸
     *
     * @param image 图片字节（JPEG/PNG 等）
     * @return 人脸列表，按面积从大到小排序；未检测到返回空列表
     */
    List<FaceBox> detect(byte[] image);

    /**
     * 提取人脸特征
     * <p>
     * 内部流程：检测 → 取面积最大的人脸 → 对齐 → 提特征。
     * <p>
     * <b>多脸处理</b>：默认（{@code mx.face.strict-single-face=true}）画面中出现多于一张脸时
     * 直接抛出 {@link com.mx.spring.face.code.FaceCode#MULTIPLE_FACES_DETECTED MULTIPLE_FACES_DETECTED}，
     * 而不是默默取最大的一张——因为"旁边凑近一张更大的脸"会导致拿错人去比对。
     * 确实需要宽容处理时，调用方应先用 {@link #detect(byte[])} 自己选脸，
     * 再用 {@link #feature(byte[], FaceBox)} 指定，而不是把开关关掉。
     *
     * @param image 图片字节
     * @return 128 维人脸特征
     * @throws com.mx.spring.face.exception.FaceException 未检测到人脸时抛出 NO_FACE_DETECTED，
     *                                                    多脸且严格模式下抛出 MULTIPLE_FACES_DETECTED
     */
    FaceFeature feature(byte[] image);

    /**
     * 提取指定人脸的特征
     *
     * @param image 图片字节
     * @param box   {@link #detect(byte[])} 返回的人脸框
     * @return 128 维人脸特征
     */
    FaceFeature feature(byte[] image, FaceBox box);

    /**
     * 计算两个特征的余弦相似度
     *
     * @return 取值 [-1, 1]，越接近 1 越相似；判定同人的默认阈值为 0.363
     */
    double compare(FaceFeature a, FaceFeature b);

    /**
     * 在特征库中做 1:N 匹配
     * <p>
     * 采用双门限：最高分需超过 cosine-threshold，且与次高分拉开 min-gap 间隔。
     *
     * @param probe   待识别特征
     * @param gallery 特征库，元素可携带 refId 用于定位来源
     * @return 匹配结果；无匹配时 {@link MatchResult#isMatched()} 为 false
     */
    MatchResult match(FaceFeature probe, Collection<FaceFeature> gallery);

    /**
     * 人脸质量校验
     *
     * @param image 图片字节
     * @param box   {@link #detect(byte[])} 返回的人脸框
     * @return 校验结果，{@link FaceQuality#isPass()} 为 true 表示可用于入库
     */
    FaceQuality checkQuality(byte[] image, FaceBox box);

    /**
     * 整图级质量校验（一次解码 + 一次检测）
     * <p>
     * 相比"先 detect 再对第一张脸 checkQuality"，本方法能把"没人脸"与"多人脸"也当作
     * 不通过的原因返回（{@link QualityLevel#NO_FACE} / {@link QualityLevel#MULTI_FACE}），
     * 调用方不需要自己判空、也不会因为多脸而只校验了其中一张。
     * <p>
     * 默认实现基于 {@link #analyze(byte[])}，不会重复解码；实现类可以覆写以获得更直接的路径。
     *
     * @param image 图片字节
     * @return 校验结果；只有在"恰好一张脸且各项指标达标"时 {@link FaceQuality#isPass()} 才为 true
     */
    default FaceQuality checkQuality(byte[] image) {
        FaceAnalysis analysis = analyze(image);
        if (analysis == null || analysis.isNoFace()) {
            return FaceQuality.fail(QualityLevel.NO_FACE, "未检测到人脸，请正对摄像头");
        }
        if (analysis.isMultiFace()) {
            return FaceQuality.fail(QualityLevel.MULTI_FACE, "画面中有多张人脸，请确保只有一人");
        }
        return analysis.largest().getQuality();
    }

    /**
     * 一次性分析：检测 + 每张脸的质量 + 每张脸的姿态
     * <p>
     * 只解码图片<b>一次</b>，适合上传接口这类"一张图要拿全部信息"的场景；
     * 比"detect 一次 + 每张脸各 checkQuality 一次"少 N 次原图解码。
     * <p>
     * 默认实现用已有方法组合而成（会重复解码），仅为兼容自定义实现类；
     * 内置实现均覆写为单次解码的高效版本。
     *
     * @param image 图片字节
     * @return 分析结果，按面积从大到小排序；无人脸时 {@link FaceAnalysis#isNoFace()} 为 true
     */
    default FaceAnalysis analyze(byte[] image) {
        List<FaceBox> boxes = detect(image);
        if (boxes == null || boxes.isEmpty()) {
            return FaceAnalysis.empty();
        }
        List<FaceAnalysis.FaceDetail> details = new ArrayList<>(boxes.size());
        for (FaceBox box : boxes) {
            FaceQuality quality = checkQuality(image, box);
            FacePose pose = box.getLandmarks() == null ? null : estimatePose(box);
            details.add(FaceAnalysis.FaceDetail.builder()
                    .box(box)
                    .quality(quality)
                    .pose(pose)
                    .build());
        }
        return new FaceAnalysis(details);
    }

    /**
     * 由人脸关键点推算姿态
     *
     * @param box {@link #detect(byte[])} 返回的人脸框（需带关键点）
     * @return 姿态结果
     */
    FacePose estimatePose(FaceBox box);

}
