package com.mx.spring.face.core;

import lombok.Builder;
import lombok.Data;

/**
 * 人脸姿态（由 YuNet 的 5 个关键点推算，不额外依赖模型）
 *
 * @author mengxiang
 */
@Data
@Builder
public class FacePose {

    /**
     * 偏航比：(鼻尖x - 两眼中点x) / 眼距
     * <p>
     * 正视时接近 0，偏离越大说明左右偏转越多
     */
    private float yawRatio;

    /**
     * 左右对称比：|鼻尖x - 左眼x| / 眼距
     * <p>
     * 正视时接近 0.5，作为 yawRatio 的辅助校验信号
     */
    private float symmetry;

    /**
     * 朝向判定结果
     */
    private PoseDirection direction;

}
