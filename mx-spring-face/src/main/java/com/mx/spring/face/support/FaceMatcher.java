package com.mx.spring.face.support;

import com.mx.spring.face.config.FaceConfig;
import com.mx.spring.face.core.FaceFeature;
import com.mx.spring.face.core.MatchResult;

import java.util.Collection;

/**
 * 人脸 1:N 匹配（无状态）
 * <p>
 * 采用双门限：最高分需达到 {@code cosine-threshold}，且与第二名拉开 {@code min-gap}。
 * 单条底库时不存在"第二名"，间隔按最高分本身计算。
 * <p>
 * 全部比对走 {@link FaceSimilarity} 的纯 Java 余弦，<b>不占用引擎实例、不碰 native</b>：
 * 底库规模上千时，不再产生 2N 次 Mat 分配与 JNI 调用。
 *
 * @author mengxiang
 */
public final class FaceMatcher {

    private FaceMatcher() {
    }

    /**
     * 在特征库中做 1:N 匹配
     *
     * @param probe   待识别特征
     * @param gallery 特征库，元素可携带 refId 用于定位来源；null 元素会被跳过
     * @param config  阈值配置
     * @return 匹配结果；无可用候选时 {@link MatchResult#isMatched()} 为 false
     */
    public static MatchResult match(FaceFeature probe, Collection<FaceFeature> gallery,
                                    FaceConfig.Recognizer config) {
        if (probe == null || probe.getData() == null || gallery == null || gallery.isEmpty()) {
            return MatchResult.none();
        }
        FaceFeature best = null;
        FaceFeature second = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        double secondScore = Double.NEGATIVE_INFINITY;
        int counted = 0;

        for (FaceFeature candidate : gallery) {
            if (candidate == null || candidate.getData() == null) {
                continue;
            }
            counted++;
            double score = FaceSimilarity.cosine(probe, candidate);
            if (score > bestScore) {
                second = best;
                secondScore = bestScore;
                best = candidate;
                bestScore = score;
            } else if (score > secondScore) {
                second = candidate;
                secondScore = score;
            }
        }

        if (best == null) {
            return MatchResult.none();
        }
        // 库里只有一条时没有歧义，间隔直接取最高分
        double gap = second == null ? bestScore : bestScore - secondScore;
        boolean matched = bestScore >= config.getCosineThreshold() && gap >= config.getMinGap();

        return MatchResult.builder()
                .matched(matched)
                .best(best)
                .bestScore(bestScore)
                .secondScore(second == null ? 0D : secondScore)
                .gap(gap)
                .gallerySize(counted)
                .build();
    }

}
