package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 单张图片的人脸分析结果（一次解码、一次检测得到全部信息）
 * <p>
 * 相比"先 {@code detect} 再对每张脸调用 {@code checkQuality}"，本对象把一次请求里需要的
 * 检测框、质量、姿态一次性算完，避免同一张图被反复解码（原图解码是毫秒级操作，
 * 多张脸时会被放大成 N+1 次）。
 * <p>
 * 结果不可变：{@link #getFaces()} 返回的列表不可修改；人脸按面积从大到小排序，
 * {@link #largest()} 即面积最大的一张。
 *
 * @author mengxiang
 */
public class FaceAnalysis {

    private final List<FaceDetail> faces;

    public FaceAnalysis(List<FaceDetail> faces) {
        this.faces = (faces == null || faces.isEmpty())
                ? Collections.emptyList()
                : Collections.unmodifiableList(faces);
    }

    /**
     * 空结果（画面中没有人脸）
     */
    public static FaceAnalysis empty() {
        return new FaceAnalysis(Collections.emptyList());
    }

    /**
     * 全部人脸，按面积从大到小
     */
    public List<FaceDetail> getFaces() {
        return faces;
    }

    /**
     * 人脸数量
     */
    public int size() {
        return faces.size();
    }

    /**
     * 是否没有人脸
     */
    public boolean isNoFace() {
        return faces.isEmpty();
    }

    /**
     * 是否只有一张脸（打卡/门禁场景通常只接受这种）
     */
    public boolean isSingleFace() {
        return faces.size() == 1;
    }

    /**
     * 是否出现多张脸
     */
    public boolean isMultiFace() {
        return faces.size() > 1;
    }

    /**
     * 面积最大的人脸；没有人脸时返回 null
     */
    public FaceDetail largest() {
        return faces.isEmpty() ? null : faces.get(0);
    }

    /**
     * 单张人脸的完整信息
     */
    @Data
    @Builder
    public static class FaceDetail {

        /**
         * 人脸框（含 5 个关键点与检测置信度），坐标基于原图
         */
        private FaceBox box;

        /**
         * 质量校验结果
         */
        private FaceQuality quality;

        /**
         * 姿态结果；人脸框缺少关键点时为 null
         */
        private FacePose pose;

    }

}
