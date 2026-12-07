package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/12/7.
 * @Time: 16:38.
 * @Description:
 */
@Data
@Builder
public class FaceLivenessResult {

    /**
     * 是否通过
     */
    private boolean pass;

    /**
     * 给用户看的提示语，可直接展示在前端
     */
    private String message;

    /**
     * 可用于识别的候选帧，按检测置信度从高到低
     * <p>
     * 只有 pass=true 时非空。调用方应依次尝试，取第一张质量校验通过的帧去提特征——
     * 因为"回正的那一帧"恰好闭眼或轻微抖动是有可能的，留几个备选比直接失败体验好。
     */
    private List<FaceLivenessFrame> candidates;

    /**
     * 总帧数
     */
    private int totalFrames;

    /**
     * 有效帧数（检测到人脸的帧）
     */
    private int validFrames;

    /**
     * 实际出现的最大偏转幅度（绝对值），仅用于排查
     */
    private float maxTurn;

    /**
     * 偏转幅度的变化量：max|yaw| - min|yaw|
     * <p>
     * 这才是“有没有转头”的真正依据：静止的照片无论 yaw 是 0 还是 0.9，这个值恒为 0。
     */
    private float turnRange;

    /**
     * 眼线倾角的变化范围（度）
     */
    private float tiltRange;

    /**
     * 失败结果
     */
    public static FaceLivenessResult fail(String message, int total, int valid, float maxTurn, float turnRange, float tiltRange) {
        return FaceLivenessResult.builder()
                .pass(false)
                .message(message)
                .candidates(List.of())
                .totalFrames(total)
                .validFrames(valid)
                .maxTurn(maxTurn)
                .turnRange(turnRange)
                .tiltRange(tiltRange)
                .build();
    }
}
