package com.ceshi.app.face;

import com.ceshi.app.config.FaceLivenessProperties;
import com.mx.spring.face.core.FaceBox;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 转头活体判定（无状态，纯计算）
 * <p>
 * 输入是同一秒内连拍的若干帧，输出"是不是真人在配合转头"。
 *
 * <h3>为什么平面照片过不去</h3>
 * 核心判据是 {@code yawRatio = (鼻尖x - 两眼中点x) / 眼距}。
 * <p>
 * 真人鼻尖相对两眼的冠状面突出约 25mm，眼距约 64mm，绕垂直轴转 θ 度后
 * {@code yawRatio ≈ 0.39·sinθ}（测到的 0.23 正好对应约 35 度侧脸）。
 * 而平面照片上鼻尖与眼角同处一个平面，没有这个"突出量"，只能靠透视压缩凑出假信号，
 * 量级只有 {@code (半眼距/镜头距离)·sinθ}：拿在 40cm 外，整个转到 90 度也只有 0.04。
 * <p>
 * 另外，平面照片在镜头前做<b>平移、旋转、缩放、翻转</b>都属于仿射变换，分子分母同比变化，
 * {@code yawRatio} 完全不改——把照片怎么摆、怎么转、怎么凑近都不行。
 * 这就是"照片转不动"的数学依据。
 * <p>
 * 唯一能被伪造的是"把照片在三维空间里倾斜"（产生透视），但幅度极小且需要持在很近的距离，
 * 实际上一方面到不了 0.15，另一方面还要同时满足"回正"和"检测持续命中"，做不到。
 * <p>
 * <b>判据用的是变化量而不是绝对值</b>：只看"有没有出现过很大的偏转"是不够的——
 * 一张本来就拍得偏 0.15~0.20 的侧脸照片举着不动，既满足"偏转够大"又满足"最后在回正范围"，
 * 静止照片就直接过关了。改成看 {@code max|yaw| - min|yaw|} 后，静止帧的变化量恒为 0，
 * 必须真的从一侧转到另一侧（或从正脸转出去再转回来）才能达标。
 *
 * <h3>四条判据</h3>
 * <ol>
 *   <li><b>有效帧数够</b>：这一秒里人一直在镜头前</li>
 *   <li><b>偏转变过</b>：{@code max|yaw| - min|yaw|} 够大，证明真的转了头而不只是举着一张斜着的图</li>
 *   <li><b>最后回正了</b>：证明是"转出去再转回来"，且给出可用于识别的正脸帧</li>
 *   <li><b>眼线倾角稳定</b>：辅助判据，挡住"把照片歪着转"这类操作。</li>
 * </ol>
 *
 * @author mengxiang
 */
public final class FaceLivenessChecker {

    private FaceLivenessChecker() {
    }

    /**
     * 单帧采样
     * <p>
     * 由调用方在借出引擎期间填充：检测到脸就带上框、偏航比、眼线倾角；
     * 没检测到脸时 {@link #faceFound} 为 false，其余字段无意义。
     */
    @Data
    @Builder
    public static class Frame {

        /**
         * 帧序号，从 0 开始，对应前端上传数组的下标
         */
        private int index;

        /**
         * 这一帧是否检测到人脸
         */
        private boolean faceFound;

        /**
         * 原始图片字节，用于最终提特征；没有脸时为 null
         */
        private byte[] image;

        /**
         * 人脸框（含关键点）
         */
        private FaceBox box;

        /**
         * 偏航比：正脸接近 0，越侧越大
         */
        private float yawRatio;

        /**
         * 两眼连线的倾斜角（度，取绝对值）：正脸接近 0，歪头变大
         */
        private float eyeTilt;

        /**
         * 检测置信度，用于在多个回正帧里挑最稳的一帧
         */
        private float detectScore;

        /**
         * 构造一个"没检测到脸"的帧
         */
        public static Frame miss(int index) {
            return Frame.builder().index(index).faceFound(false).build();
        }

    }

    /**
     * 判定结果
     */
    @Data
    @Builder
    public static class Result {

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
        private List<Frame> candidates;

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
        static Result fail(String message, int total, int valid, float maxTurn, float turnRange, float tiltRange) {
            return Result.builder()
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

    /**
     * 执行判定
     *
     * @param frames 连续帧，按拍摄顺序排列（下标 0 最早）
     * @param cfg    判定参数
     * @return 判定结果；pass=true 时 {@link Result#getCandidates()} 非空
     */
    public static Result check(List<Frame> frames, FaceLivenessProperties cfg) {
        int total = frames == null ? 0 : frames.size();

        // ---- 0. 基本数量检查：太少无法覆盖"转出去再转回来" ----
        if (total < cfg.getMinAcceptFrames()) {
            return Result.fail("拍摄帧数不足，请重试", total, 0, 0f, 0f, 0f);
        }

        List<Frame> valid = new ArrayList<>(total);
        for (Frame frame : frames) {
            if (frame != null && frame.isFaceFound()) {
                valid.add(frame);
            }
        }
        int validCount = valid.size();

        // ---- 1. 有效帧数：这一秒里人得一直在镜头前 ----
        if (validCount < cfg.getMinValidFrames()) {
            return Result.fail("没有持续识别到人脸，请正对摄像头重试", total, validCount, 0f, 0f, 0f);
        }

        // ---- 2. 转头幅度：必须真的“动过”，并且幅度够 ----
        // 注意这里判的是【变化量】而不是【绝对值】。
        // 只判绝对值会留一个口子：拿一张偏转正好在 0.15~0.20 之间的侧脸照片举着不动，
        // 既满足“最大偏转够大”，又满足“最后处于回正范围”，整张静止的照片就直接过了。
        // 改成判 max|yaw| - min|yaw| 后，静止照片（不管 yaw 是 0 还是 0.9）恒为 0，必被拦。
        float maxAbs = 0f;
        float minAbs = Float.MAX_VALUE;
        for (Frame frame : valid) {
            float abs = Math.abs(frame.getYawRatio());
            maxAbs = Math.max(maxAbs, abs);
            minAbs = Math.min(minAbs, abs);
        }
        float turnRange = validCount <= 1 ? 0f : maxAbs - minAbs;
        if (turnRange < cfg.getTurnThreshold()) {
            return Result.fail("没有检测到转头动作，请按提示轻轻转一下头", total, validCount, maxAbs, turnRange, 0f);
        }

        // ---- 3. 回正：从末尾往前找若干有效帧，至少一帧回到正脸 ----
        List<Frame> candidates = new ArrayList<>();
        int checked = 0;
        for (int i = total - 1; i >= 0 && checked < cfg.getReturnCheckFrames(); i--) {
            Frame frame = frames.get(i);
            if (frame == null || !frame.isFaceFound()) {
                continue;
            }
            checked++;
            if (Math.abs(frame.getYawRatio()) <= cfg.getReturnThreshold()) {
                candidates.add(frame);
            }
        }
        if (candidates.isEmpty()) {
            return Result.fail("请把脸转回正前方再试一次", total, validCount, maxAbs, turnRange, 0f);
        }
        // 回正帧里挑检测最稳的排前面，Service 依次尝试质量校验
        candidates.sort(Comparator.comparingDouble(Frame::getDetectScore).reversed());

        // ---- 4. 眼线倾角：辅助判据，挡住把照片歪着转 ----
        float minTilt = Float.MAX_VALUE;
        float maxTilt = -Float.MAX_VALUE;
        for (Frame frame : valid) {
            minTilt = Math.min(minTilt, frame.getEyeTilt());
            maxTilt = Math.max(maxTilt, frame.getEyeTilt());
        }
        float tiltRange = validCount <= 1 ? 0f : maxTilt - minTilt;
        if (tiltRange > cfg.getMaxEyeTilt()) {
            return Result.fail("画面角度异常，请用本人手机正面拍摄", total, validCount, maxAbs, turnRange, tiltRange);
        }

        return Result.builder()
                .pass(true)
                .message("活体检测通过")
                .candidates(candidates)
                .totalFrames(total)
                .validFrames(validCount)
                .maxTurn(maxAbs)
                .turnRange(turnRange)
                .tiltRange(tiltRange)
                .build();
    }

    /**
     * 计算两眼连线的倾斜角（度，0~90）
     * <p>
     * 取绝对值并分别对 dy / dx 取绝对值，是为了不受"左眼在图像左侧还是右侧"影响：
     * 摄像头镜像、前置/后置切换都可能让左右眼在像素坐标上互换，只要关心"歪了多少度"即可。
     * <p>
     * 正脸约 0~3 度；歪头 45 度就是 45 度；极端侧脸因 dx 趋近 0 会趋近 90 度。
     *
     * @param box 人脸框（需带关键点）
     * @return 倾斜角；关键点缺失时返回 0
     */
    public static float eyeTilt(FaceBox box) {
        if (box == null || box.getLandmarks() == null) {
            return 0f;
        }
        float dx = Math.abs(box.getLandmarks().getLeftEyeX() - box.getLandmarks().getRightEyeX());
        float dy = Math.abs(box.getLandmarks().getLeftEyeY() - box.getLandmarks().getRightEyeY());
        if (dx <= 0.0001f && dy <= 0.0001f) {
            return 0f;
        }
        return (float) Math.toDegrees(Math.atan2(dy, dx));
    }

}
