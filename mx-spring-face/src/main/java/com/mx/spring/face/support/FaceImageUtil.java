package com.mx.spring.face.support;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.core.FaceBox;
import com.mx.spring.face.core.FaceLandmarks;
import com.mx.spring.face.exception.FaceException;
import lombok.extern.slf4j.Slf4j;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.core.MatOfDouble;
import org.opencv.core.Rect;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.util.Iterator;

/**
 * 人脸图片工具
 * <p>
 * 业务层通过本类完成字节流与 OpenCV Mat 之间的转换，无需直接接触 OpenCV 类型。
 * <p>
 * <b>注意</b>：OpenCV 的 {@link Mat} 占用原生内存且不受 GC 管理，
 * 本类返回的 Mat 必须由调用方在 finally 中调用 {@link Mat#release()} 释放。
 *
 * @author mengxiang
 */
@Slf4j
public final class FaceImageUtil {

    private FaceImageUtil() {
    }

    /**
     * 解码图片字节为 BGR Mat，并对像素数做上限拦截
     * <p>
     * 拦截发生在真正解码像素<b>之前</b>：只解析图片头拿宽高，因此即使传入的是解压炸弹，
     * 也不会先占用一大块原生内存再报错。图片格式无法通过图片头识别时（例如部分 webp），
     * 校验会跳过，行为与不限制一致，不会误伤正常的图片。
     *
     * @param imageBytes 图片字节
     * @param maxPixels  像素数上限（宽 × 高），0 或负数表示不限制
     * @throws FaceException 入参为空、像素数超限或无法解码
     */
    public static Mat decode(byte[] imageBytes, long maxPixels) {
        OpenCvNativeLoader.ensureLoaded();
        if (imageBytes == null || imageBytes.length == 0) {
            throw new FaceException(FaceCode.INVALID_IMAGE, "图片内容为空");
        }
        checkPixelLimit(imageBytes, maxPixels);
        // MatOfByte 占用原生内存，必须显式释放（Mat 未实现 AutoCloseable，只能 try/finally）
        MatOfByte buf = new MatOfByte(imageBytes);
        try {
            Mat mat = Imgcodecs.imdecode(buf, Imgcodecs.IMREAD_COLOR);
            if (mat.empty()) {
                mat.release();
                throw new FaceException(FaceCode.INVALID_IMAGE, "图片无法解码，长度=" + imageBytes.length);
            }
            return mat;
        } finally {
            buf.release();
        }
    }

    /**
     * 只读图片头获取宽高，不做像素解码
     * <p>
     * 用 JDK 自带的 ImageIO 实现，不引入任何第三方依赖；耗时在微秒级，
     * 相对 imdecode（毫秒级）可以忽略。
     *
     * @return [宽, 高]；格式无法识别时返回 null
     */
    private static int[] readDimension(byte[] imageBytes) {
        try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(imageBytes))) {
            if (stream == null) {
                return null;
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                // 第三个参数 true 表示只读头信息，不解析像素数据
                reader.setInput(stream, true, true);
                return new int[]{reader.getWidth(0), reader.getHeight(0)};
            } finally {
                reader.dispose();
            }
        } catch (Exception | LinkageError e) {
            // LinkageError 兼顾精简 JRE（jlink 裁掉 java.desktop）没有 ImageIO 的情况
            log.debug("读取图片头失败，跳过像素数校验", e);
            return null;
        }
    }

    /**
     * 像素数超限时直接报错，避免原生内存被单张图片吃满
     */
    private static void checkPixelLimit(byte[] imageBytes, long maxPixels) {
        if (maxPixels <= 0L) {
            return;
        }
        int[] size = readDimension(imageBytes);
        if (size == null || size[0] <= 0 || size[1] <= 0) {
            return;
        }
        long pixels = (long) size[0] * size[1];
        if (pixels > maxPixels) {
            throw new FaceException(FaceCode.INVALID_IMAGE,
                    "图片尺寸过大: " + size[0] + "x" + size[1] + " = " + pixels
                            + " 像素，超过上限 " + maxPixels);
        }
    }

    /**
     * 转灰度图，返回新的 Mat，调用方负责释放
     */
    public static Mat toGray(Mat src) {
        Mat gray = new Mat();
        Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY);
        return gray;
    }

    /**
     * 计算拉普拉斯方差，越大越清晰
     */
    public static float laplacianVariance(Mat gray) {
        Mat lap = new Mat();
        MatOfDouble mean = new MatOfDouble();
        MatOfDouble stddev = new MatOfDouble();
        try {
            Imgproc.Laplacian(gray, lap, CvType.CV_64F);
            Core.meanStdDev(lap, mean, stddev);
            double sd = stddev.get(0, 0)[0];
            return (float) (sd * sd);
        } finally {
            lap.release();
            mean.release();
            stddev.release();
        }
    }

    /**
     * 先把图像缩放到固定尺寸再算拉普拉斯方差
     * <p>
     * 拉普拉斯方差对<b>图像尺度极其敏感</b>：同一张脸在原图（1080x1920，人脸区域 459x549）
     * 上算出来是 26，缩到长边 960 后是 95，缩到 480 后是 282。如果直接在原尺寸上算，
     * 这个阈值就没法跨照片比较——分辨率高的照片天然分低，人脸小的照片天然分高，
     * 结果就是“清晰的显糊、糊的显清晰”。
     * <p>
     * 因此计算前统一缩放到 {@code side} 见方，把“尺度”这个变量消掉，阈值才有绝对意义。
     * 缩放用 {@code INTER_AREA}（缩小时按区域平均，不会像线性插值那样自己制造高频）。
     *
     * @param gray 人脸区域灰度图
     * @param side 归一化边长
     */
    public static float laplacianVarianceAtFixedSize(Mat gray, int side) {
        Mat small = new Mat();
        try {
            Imgproc.resize(gray, small, new Size(side, side), 0, 0, Imgproc.INTER_AREA);
            return laplacianVariance(small);
        } finally {
            small.release();
        }
    }

    /**
     * 计算平均亮度（需传入灰度图）
     */
    public static float meanBrightness(Mat gray) {
        MatOfDouble mean = new MatOfDouble();
        MatOfDouble stddev = new MatOfDouble();
        try {
            Core.meanStdDev(gray, mean, stddev);
            return (float) mean.get(0, 0)[0];
        } finally {
            mean.release();
            stddev.release();
        }
    }

    /**
     * 按人脸框裁剪人脸区域，超出边界的部分自动收敛到图内
     *
     * @return 裁剪出的子图，调用方负责释放；人脸框完全在图外时抛异常
     */
    public static Mat cropFace(Mat src, FaceBox box) {
        int x = Math.max(0, (int) box.getX());
        int y = Math.max(0, (int) box.getY());
        int w = (int) box.getWidth();
        int h = (int) box.getHeight();
        if (x >= src.cols() || y >= src.rows()) {
            throw new FaceException(FaceCode.INVALID_IMAGE, "人脸框超出图片范围");
        }
        w = Math.min(w, src.cols() - x);
        h = Math.min(h, src.rows() - y);
        if (w <= 0 || h <= 0) {
            throw new FaceException(FaceCode.INVALID_IMAGE, "人脸框尺寸非法");
        }
        Mat roi = new Mat(src, new Rect(x, y, w, h));
        try {
            // 复制一份，脱离原图数据，避免调用方释放时影响源图
            Mat copy = new Mat();
            roi.copyTo(copy);
            return copy;
        } finally {
            // roi 只是源图数据的一个视图（仅占一个 Mat 头），但同样属于原生资源，保持释放纪律
            roi.release();
        }
    }

    /**
     * 等比缩放到指定最长边（只缩不放）
     *
     * @param maxSide 允许的最大边长，0 或负数表示不限制
     * @return 缩放后的新 Mat，<b>调用方负责释放</b>；原图未超过上限时返回 {@code null}，
     * 表示无需缩放，调用方可直接使用原图（避免多拷贝一次全图）
     */
    public static Mat resizeIfLarger(Mat src, int maxSide) {
        if (maxSide <= 0) {
            return null;
        }
        int w = src.cols();
        int h = src.rows();
        int longer = Math.max(w, h);
        if (longer <= maxSide) {
            return null;
        }
        double scale = (double) maxSide / longer;
        Mat dst = new Mat();
        Imgproc.resize(src, dst,
                new Size(Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale))),
                0, 0, Imgproc.INTER_LINEAR);
        return dst;
    }

    /**
     * 把人脸框及其关键点按比例还原到原图坐标系
     * <p>
     * 检测在小图上做，但对外暴露的坐标必须在原图上——否则调用方拿 box 去原图裁剪会偏到别处。
     *
     * @param box   小图坐标系下的检测结果
     * @param scale 还原比例（原图尺寸 / 小图尺寸），等于 1 时原样返回
     */
    public static FaceBox rescaleBox(FaceBox box, double scale) {
        if (scale == 1.0D || box == null) {
            return box;
        }
        FaceLandmarks lm = box.getLandmarks();
        FaceLandmarks rescaledLm = null;
        if (lm != null) {
            rescaledLm = FaceLandmarks.builder()
                    .rightEyeX(scaleCoord(lm.getRightEyeX(), scale))
                    .rightEyeY(scaleCoord(lm.getRightEyeY(), scale))
                    .leftEyeX(scaleCoord(lm.getLeftEyeX(), scale))
                    .leftEyeY(scaleCoord(lm.getLeftEyeY(), scale))
                    .noseX(scaleCoord(lm.getNoseX(), scale))
                    .noseY(scaleCoord(lm.getNoseY(), scale))
                    .rightMouthX(scaleCoord(lm.getRightMouthX(), scale))
                    .rightMouthY(scaleCoord(lm.getRightMouthY(), scale))
                    .leftMouthX(scaleCoord(lm.getLeftMouthX(), scale))
                    .leftMouthY(scaleCoord(lm.getLeftMouthY(), scale))
                    .build();
        }
        return FaceBox.builder()
                .x(scaleCoord(box.getX(), scale))
                .y(scaleCoord(box.getY(), scale))
                .width(scaleCoord(box.getWidth(), scale))
                .height(scaleCoord(box.getHeight(), scale))
                .score(box.getScore())
                .landmarks(rescaledLm)
                .build();
    }

    private static float scaleCoord(float value, double scale) {
        return (float) (value * scale);
    }

}
