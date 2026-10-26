package com.mx.spring.face.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 人脸识别配置
 *
 * @author mengxiang
 */
@Data
@ConfigurationProperties(prefix = "mx.face")
public class FaceConfig {

    /**
     * 是否启用人脸识别模块
     * <p>
     * 注意：模块的装配开关由 {@code MxFaceAutoConfiguration} 上的
     * {@code @ConditionalOnProperty(prefix = "mx.face", name = "enabled")} 决定，
     * 业务代码<b>不会</b>读取这个字段。保留它是为了让配置文件有对应的元数据提示，
     * 避免使用者以为改了字段就能生效。
     */
    private boolean enabled = true;

    /**
     * 画面中出现多张人脸时是否严格拒绝
     * <p>
     * 默认 {@code true}：{@code feature(byte[])} 检测到多于一张脸时直接抛出
     * {@code MULTIPLE_FACES_DETECTED}，而不是悄悄取面积最大的那张。
     * 打卡/门禁场景里，旁边凑近一张更大的脸会导致拿错人去比对，属于"认错人"级事故，
     * 因此默认不放过；确实需要宽容处理时再显式关掉。
     * <p>
     * 显式指定人脸的 {@code feature(byte[], FaceBox)} 不受此开关影响。
     */
    private boolean strictSingleFace = true;

    /**
     * 解码图片的像素数上限（宽 × 高）
     * <p>
     * 在真正解码像素之前，先用图片头里的宽高做一次拦截，防止超大图/解压炸弹
     * 把原生内存（不受堆大小约束）打爆。默认 1 亿像素，足以覆盖所有常见相机与手机，
     * 正常图片不会触发。
     * <p>
     * 设为 0 或负数表示不限制（不建议在有外部上传入口的环境关闭）。
     */
    private long maxImagePixels = 100_000_000L;

    /**
     * 引擎实例数
     * <p>
     * 模型非线程安全，靠多实例支撑并发。
     * 每个实例常驻内存约 37MB（SFace 模型），pool-size=1 时等价于串行处理，
     * 考勤场景 QPS 很低，保持 1 即可。
     * <p>
     * 只有 {@code detect} / {@code feature} 会占用引擎实例；
     * {@code compare} / {@code match} / {@code checkQuality} / {@code estimatePose}
     * 都是无状态计算，不排队。
     */
    private int poolSize = 1;

    /**
     * 从池中获取引擎的最大等待毫秒数
     */
    private long borrowTimeout = 3000L;

    /**
     * 检测器配置
     */
    private Detector detector = new Detector();

    /**
     * 特征提取器配置
     */
    private Recognizer recognizer = new Recognizer();

    /**
     * 质量校验配置
     */
    private Quality quality = new Quality();

    /**
     * 姿态判定配置
     */
    private Pose pose = new Pose();

    @Data
    public static class Detector {

        /**
         * YuNet 模型文件路径（face_detection_yunet_2023mar.onnx）
         * <p>
         * 留空使用模块内置模型（首次运行解压到 {@code ${user.home}/.mx-face-models} 下的版本子目录）。
         * 显式配置时必须指向真实存在的文件。
         */
        private String model = "";

        /**
         * 检测前允许的最大边长（宽高中较大的一条），0 表示不限制
         * <p>
         * YuNet 的耗时与输入分辨率强相关，但<b>置信度与分辨率并不是正相关</b>：
         * 同一张 1080x1920 的自拍直接检测只有 0.65~0.89，缩到长边 960 后升到 0.93 以上。
         * 原因是模型锚框尺寸固定，输入图越大，同一张脸在特征图上占的格子越少，越容易漏检。
         * 实测（4 张 1080x1920 自拍，YuNet 2023mar）：
         * <pre>
         *   长边      1920       1600       1280       960        640
         *   置信度    0.66~0.89  0.80~0.91  0.90~0.92  0.93~0.94  0.94
         *   耗时      179ms      -          79ms       23ms       9.5ms
         * </pre>
         * 因此默认 960：置信度回到安全区，检测耗时降到原来的 1/8。
         * <p>
         * 超过该值的图会先等比缩小再检测，检出的人脸框与 10 个关键点随后按同一比例
         * <b>还原回原图坐标系</b>，对调用方完全透明。
         * <b>提特征仍然使用原图</b>（按还原后的坐标裁切），识别精度不受此值影响。
         * <p>
         * 只能缩小不能放大：小于该值的图原样检测，不产生任何额外拷贝。
         * 合影或远距离抓拍（人脸在画面中很小）可以调高到 1600，代价是耗时上升。
         */
        private int maxSide = 960;

        /**
         * 检测置信度阈值
         * <p>
         * 默认 0.85 而不是 OpenCV 示例里的 0.9：实测戴眼镜、小幅仰拍的正脸会落在
         * 0.85~0.90，卡 0.9 会直接漏检。再往下调到 0.7 以下误检才会明显上升。
         */
        private float scoreThreshold = 0.85f;

        /**
         * NMS 阈值
         */
        private float nmsThreshold = 0.3f;

        /**
         * NMS 前保留的候选框数量
         */
        private int topK = 5000;

    }

    @Data
    public static class Recognizer {

        /**
         * SFace 模型文件路径（face_recognition_sface_2021dec.onnx）
         * <p>
         * 留空使用模块内置模型（首次运行解压到 {@code ${user.home}/.mx-face-models} 下的版本子目录）。
         * 显式配置时必须指向真实存在的文件。
         */
        private String model = "";

        /**
         * 余弦相似度阈值，OpenCV 官方建议 0.363
         */
        private double cosineThreshold = 0.363D;

        /**
         * 1:N 匹配时 top1 与 top2 的最小间隔
         * <p>
         * 用于避免"认错人"：第一第二名分数接近时判定为不可信。
         * 注意只有一条底库特征时不存在"第二名"，此时间隔按最高分本身计算。
         */
        private double minGap = 0.05D;

    }

    @Data
    public static class Quality {

        /**
         * 人脸框宽度占整图宽度的最小比例
         */
        private float minFaceRatio = 0.25f;

        /**
         * 清晰度下限（拉普拉斯方差），低于此值判定为模糊
         * <p>
         * 计算前会把人脸区域<b>统一缩放到 128x128</b>，所以这个阈值与照片分辨率、
         * 人脸在画面中占多大都无关，可以直接当绝对值用。
         * <p>
         * 实测标定（4 张 1080x1920 清晰自拍，对人脸区域叠加不同强度的高斯模糊，σ 越大越糊）：
         * <pre>
         *   照片           清晰   σ=1.0  σ=1.5  σ=2.0  σ=2.5  σ=3.5
         *   01d4601b      556    448    365    287    227    142
         *   4d838638      353    280    224    171    132     81
         *   b885e3ff      259    199    155    119     93     60
         *   ffd54716      289    244    204    165    133     87
         * </pre>
         * 阈值取 150：
         * <ul>
         *   <li>清晰图全部放行（最低 259，有充足余量）</li>
         *   <li>σ≤1.5 的轻微模糊也全部放行（人眼几乎无感的程度不该罚）</li>
         *   <li>σ=2.5 的明显模糊能拦住大半，σ=3.5 的全拦</li>
         * </ul>
         * <p>
         * <b>为什么不再调高</b>：不同人的皮肤纹理、光线柔和度差异，会让人脸的高频成分
         * 相差一倍以上（上表“清晰”列就从 259 到 556）。阈值定到 200 以上时，纹理细的脸
         * 在 σ=1.0（几乎看不出糊）就会被判模糊，而纹理丰富的脸就算 σ=2.5（肉眼已明显发糊）
         * 也能混过去——绝对阈值本身分不开这两类，不如把门稍开一些，
         * 让真正对精度有影响的劣质图（σ≥2.5）去靠前面的检测置信度拦。
         * <p>
         * <b>定位</b>：这是服务端兜底。真正的实时质量引导应由前端在预览阶段完成
         * （连续帧判定、实时提示用户调整），不要在服务端把阈值卡得太死。
         * <p>
         * 注意不要拿旧版本的数值来用：旧版直接在人脸区域原始像素上算方差，
         * 数值会随分辨率剧烈变化（同一张脸 1920 上只有 26，960 上 95，480 上 282），
         * 与现在这个归一化后的口径完全不同。
         */
        private float minBlurVariance = 150f;

        /**
         * 平均亮度下限
         */
        private float minBrightness = 40f;

        /**
         * 平均亮度上限
         */
        private float maxBrightness = 220f;

        /**
         * 检测置信度下限
         * <p>
         * 这是对 {@code mx.face.detector.score-threshold} 的二次兜底：
         * 低于检测阈值的脸本来就不会出现在检测结果里，所以两者相等时本项恒为通过。
         * 只有把本项调到比检测阈值更高时它才会真正起作用（用于更严格的入库质量门槛）。
         */
        private float minDetectScore = 0.85f;

    }

    @Data
    public static class Pose {

        /**
         * 正视判定阈值：|yawRatio| 小于该值视为正视
         * <p>
         * 这是"是否明显偏头"的粗门限，不是角度计。0.3 约等于允许 ±25°，
         * 宁可放宽也不要误拦正脸的用户。
         */
        private float yawThreshold = 0.3f;

    }

}
