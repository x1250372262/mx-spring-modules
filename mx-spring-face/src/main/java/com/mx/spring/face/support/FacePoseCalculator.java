package com.mx.spring.face.support;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.config.FaceConfig;
import com.mx.spring.face.core.FaceBox;
import com.mx.spring.face.core.FaceLandmarks;
import com.mx.spring.face.core.FacePose;
import com.mx.spring.face.core.PoseDirection;
import com.mx.spring.face.exception.FaceException;

/**
 * 人脸姿态推算（无状态）
 * <p>
 * 只用 YuNet 已经给出的 5 个关键点做几何推算，不额外加载模型、不做矩阵运算，
 * 因此<b>不依赖引擎实例</b>，也不走引擎池排队。
 * <p>
 * 这里算的是"是否明显偏头"的粗判，不是精确角度：{@code yawRatio} 用眼距归一化后，
 * 取值与头部左右偏转程度单调相关，配合阈值即可判断正视/侧脸。
 *
 * @author mengxiang
 */
public final class FacePoseCalculator {

    private FacePoseCalculator() {
    }

    /**
     * 由人脸框（需带关键点）推算姿态
     *
     * @param box    检测结果，必须携带关键点
     * @param config 姿态判定配置
     * @throws FaceException 人脸框缺少关键点
     */
    public static FacePose estimate(FaceBox box, FaceConfig.Pose config) {
        FaceLandmarks lm = box == null ? null : box.getLandmarks();
        if (lm == null) {
            throw new FaceException(FaceCode.ENGINE_ERROR, "人脸框缺少关键点，无法计算姿态");
        }
        float eyeDistance = lm.eyeDistance();
        // 关键点重合（极端侧脸）时无法判定，按正视返回
        if (eyeDistance <= 1e-6f) {
            return FacePose.builder()
                    .yawRatio(0f)
                    .symmetry(0.5f)
                    .direction(PoseDirection.FRONT)
                    .build();
        }
        float yawRatio = (lm.getNoseX() - lm.eyeCenterX()) / eyeDistance;
        float symmetry = Math.abs(lm.getNoseX() - lm.getLeftEyeX()) / eyeDistance;

        PoseDirection direction;
        if (Math.abs(yawRatio) <= config.getYawThreshold()) {
            direction = PoseDirection.FRONT;
        } else {
            // 头向用户自身左侧偏转时，鼻尖在图像中向 +x 方向移动，故 yawRatio > 0 记为 LEFT
            direction = yawRatio > 0 ? PoseDirection.LEFT : PoseDirection.RIGHT;
        }
        return FacePose.builder()
                .yawRatio(yawRatio)
                .symmetry(symmetry)
                .direction(direction)
                .build();
    }

}
