package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

/**
 * 人脸 1:N 匹配结果
 * <p>
 * 采用双门限判定：最高分需超过阈值，且与第二名拉开足够间隔，避免"认错人"
 *
 * @author mengxiang
 */
@Data
@Builder
public class MatchResult {

    /**
     * 是否判定为同一人
     */
    private boolean matched;

    /**
     * 最佳匹配到的特征（含 refId，可定位到来源）
     */
    private FaceFeature best;

    /**
     * 最高相似度
     */
    private double bestScore;

    /**
     * 次高相似度
     */
    private double secondScore;

    /**
     * top1 与 top2 的间隔，越大越可信
     */
    private double gap;

    /**
     * 实际参与比对的有效候选数量（特征为 null 的条目会被跳过）
     * <p>
     * 用来区分 {@link #gap} 的含义：
     * 只有 1 条候选时不存在"第二名"，此时 gap 等于最高分本身；
     * 多于 1 条时 gap 才是 top1 - top2。调用方可以据此判断匹配结果是否值得信任。
     */
    private int gallerySize;

    /**
     * 最佳匹配特征所属的业务标识，未匹配到时为 null
     */
    public String getBestRefId() {
        return best == null ? null : best.getRefId();
    }

    /**
     * 未匹配到任何人
     */
    public static MatchResult none() {
        return MatchResult.builder()
                .matched(false)
                .bestScore(0D)
                .secondScore(0D)
                .gap(0D)
                .gallerySize(0)
                .build();
    }

}
