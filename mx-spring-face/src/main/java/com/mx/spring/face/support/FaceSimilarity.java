package com.mx.spring.face.support;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.core.FaceFeature;
import com.mx.spring.face.exception.FaceException;
import lombok.extern.slf4j.Slf4j;

/**
 * 人脸特征相似度计算
 * <p>
 * <b>为什么不用 OpenCV 的 {@code FaceRecognizerSF.match}</b>：
 * <ol>
 *     <li>它每次调用都要把两个 float[] 复制进 <b>两块新的 Mat</b>（原生内存分配 + 释放），
 *         一次 1:N 比对就是 2N 次分配 + N 次 JNI 调用，底库上千人时这是明确瓶颈；</li>
 *     <li>它返回的就是余弦相似度 {@code dot(a, b) / (|a| * |b|)}，没有任何额外处理，
 *         在 Java 侧用同样公式计算<b>数学上完全等价</b>，差异只有 float 精度的 1e-7 量级，
 *         远小于 0.363 这类阈值所需的余量。</li>
 * </ol>
 * <p>
 * 因此这里直接做纯 Java 计算：单次比对只是两輪 128 维乘加（亚微秒级），
 * 不碰 native、不占引擎实例、不需要加锁。
 * <p>
 * <b>降级处理</b>：特征为零向量时余弦无定义（分母为 0），此时返回 0（视为不相似），
 * 而不是产出 NaN 污染后续的阈值判定。
 *
 * @author mengxiang
 */
@Slf4j
public final class FaceSimilarity {

    private FaceSimilarity() {
    }

    /**
     * 计算两个特征的人脸余弦相似度
     *
     * @return 取值 [-1, 1]，越接近 1 越相似
     * @throws FaceException 特征为空或维度不一致（FEATURE_DIM_MISMATCH）
     */
    public static double cosine(FaceFeature a, FaceFeature b) {
        if (a == null || b == null) {
            throw new FaceException(FaceCode.FEATURE_DIM_MISMATCH, "人脸特征为空");
        }
        float[] left = a.getData();
        float[] right = b.getData();
        if (left == null || right == null) {
            throw new FaceException(FaceCode.FEATURE_DIM_MISMATCH, "人脸特征为空");
        }
        if (left.length != right.length) {
            throw new FaceException(FaceCode.FEATURE_DIM_MISMATCH,
                    "人脸特征维度不一致: " + left.length + " vs " + right.length);
        }
        if (left.length == 0) {
            throw new FaceException(FaceCode.FEATURE_DIM_MISMATCH, "人脸特征维度为 0");
        }
        return cosine(left, right);
    }

    /**
     * 计算两个特征向量的余弦相似度
     * <p>
     * 用 double 做累加，避免 float 累加在大维度下的精度损失；输入仍是 float，无需转换数组。
     *
     * @return 取值 [-1, 1]；任一向量为零向量时返回 0
     */
    public static double cosine(float[] a, float[] b) {
        double dot = 0D;
        double normA = 0D;
        double normB = 0D;
        for (int i = 0; i < a.length; i++) {
            double x = a[i];
            double y = b[i];
            dot += x * y;
            normA += x * x;
            normB += y * y;
        }
        double denominator = Math.sqrt(normA) * Math.sqrt(normB);
        if (denominator <= 0D) {
            // 零向量：余弦无定义，按"完全不相似"处理，避免 NaN 传播到阈值比较里
            log.debug("特征为零向量，无法计算余弦相似度，按 0 返回");
            return 0D;
        }
        double score = dot / denominator;
        // 浮点误差可能让结果略微越界，收敛到合法区间，保证与 OpenCV 的语义一致
        if (score > 1D) {
            return 1D;
        }
        if (score < -1D) {
            return -1D;
        }
        return score;
    }

}
