package com.mx.spring.face.support;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.exception.FaceException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 人脸模型定位器
 * <p>
 * 两种使用方式：
 * <ol>
 *     <li>显式配置了 {@code mx.face.detector.model} / {@code mx.face.recognizer.model} 时，使用配置的路径，
 *         路径不存在直接报错（不静默回退，避免用错模型）</li>
 *     <li>未配置时，使用模块内置在 classpath 里的模型：首次使用时解压到
 *         {@code ${user.home}/.mx-face-models/} 下的版本子目录，之后直接复用（带完整性校验）</li>
 * </ol>
 * <p>
 * OpenCV 的 {@code FaceDetectorYN.create()} / {@code FaceRecognizerSF.create()} 只接受文件路径，
 * 无法直接读 classpath 资源，所以内置模型必须先落盘。
 *
 * @author mengxiang
 */
@Slf4j
public final class FaceModelResolver {

    /**
     * 内置模型在 classpath 中的目录
     */
    private static final String RESOURCE_BASE = "com/mx/spring/face/models/";

    /**
     * 内置 YuNet 检测模型文件名
     */
    private static final String DETECTOR_FILE = "face_detection_yunet_2023mar.onnx";

    /**
     * 内置 SFace 特征模型文件名
     */
    private static final String RECOGNIZER_FILE = "face_recognition_sface_2021dec.onnx";

    /**
     * 内置模型解压目录
     */
    private static final String CACHE_DIR_NAME = ".mx-face-models";

    /**
     * 内置模型版本标识，用于隔离缓存目录
     * <p>
     * <b>换模型时必须同步改这里的值</b>：解压目录是 {@code ~/.mx-face-models/} 下以该值命名的子目录，
     * 不换版本号的话，已经部署过的机器会继续复用旧模型文件，导致"代码换了模型、运行时还是旧的"。
     */
    private static final String MODEL_VERSION = "yunet-2023mar_sface-2021dec_v1";

    private FaceModelResolver() {
    }

    /**
     * 定位 YuNet 检测模型，返回可传给 OpenCV 的绝对路径
     */
    public static String resolveDetector(String configuredPath) {
        return resolve(configuredPath, DETECTOR_FILE);
    }

    /**
     * 定位 SFace 特征模型，返回可传给 OpenCV 的绝对路径
     */
    public static String resolveRecognizer(String configuredPath) {
        return resolve(configuredPath, RECOGNIZER_FILE);
    }

    private static String resolve(String configuredPath, String fileName) {
        if (configuredPath != null && !configuredPath.isBlank()) {
            Path path = Paths.get(configuredPath.trim());
            if (!Files.isRegularFile(path)) {
                throw new FaceException(FaceCode.MODEL_NOT_FOUND, "配置的模型文件不存在: " + configuredPath);
            }
            return path.toAbsolutePath().toString();
        }
        return extractBuiltIn(fileName);
    }

    /**
     * 把内置模型解压到本地目录并返回路径；文件已存在且完整时直接复用
     */
    private static synchronized String extractBuiltIn(String fileName) {
        String resource = "/" + RESOURCE_BASE + fileName;
        // jar 内资源长度。拿不到（少数嵌套 jar 场景）时返回 null，校验退化为"存在即复用"
        Long expectedSize = resourceSize(resource);
        for (Path dir : candidateDirs()) {
            Path target = dir.resolve(fileName);
            if (isReusable(target, expectedSize)) {
                log.debug("复用已解压的内置模型: {}", target);
                return target.toAbsolutePath().toString();
            }
            try {
                Files.createDirectories(dir);
                copyResource(resource, dir, target);
                return target.toAbsolutePath().toString();
            } catch (IOException e) {
                log.warn("内置模型解压到 {} 失败，尝试其它目录", dir, e);
            }
        }
        throw new FaceException(FaceCode.MODEL_NOT_FOUND,
                "内置模型解压失败，请手动配置 mx.face.detector.model / mx.face.recognizer.model");
    }

    /**
     * 缓存是否可直接复用
     * <p>
     * 只判"文件存在"是不够的：写入过程中断电、磁盘写满都会留下一个看似存在、实则截断的文件，
     * 最终会在 {@code FaceDetectorYN.create()} 报"模型加载失败"，把排查方向引到错误的地方。
     * 所以这里比一下大小与 jar 内资源是否一致，不一致就重新解压。
     */
    private static boolean isReusable(Path target, Long expectedSize) {
        if (!Files.isRegularFile(target)) {
            return false;
        }
        if (expectedSize == null) {
            return isNonEmpty(target);
        }
        try {
            return Files.size(target) == expectedSize;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 读取 jar 内资源长度；拿不到时返回 null
     */
    private static Long resourceSize(String resource) {
        try {
            URL url = FaceModelResolver.class.getResource(resource);
            if (url == null) {
                return null;
            }
            URLConnection connection = url.openConnection();
            long length = connection.getContentLengthLong();
            return length > 0L ? length : null;
        } catch (IOException e) {
            log.debug("无法获取内置模型长度，大小校验将禁用: {}", resource, e);
            return null;
        }
    }

    /**
     * 解压目录候选：优先用户目录（跨重启保留），不可写时退回临时目录
     * <p>
     * 都带上 {@link #MODEL_VERSION} 作为子目录，保证升级模型后不会沿用旧文件。
     */
    private static Path[] candidateDirs() {
        String home = System.getProperty("user.home");
        if (home != null && !home.isBlank()) {
            return new Path[]{
                    Paths.get(home, CACHE_DIR_NAME, MODEL_VERSION),
                    Paths.get(System.getProperty("java.io.tmpdir"), CACHE_DIR_NAME, MODEL_VERSION)};
        }
        return new Path[]{Paths.get(System.getProperty("java.io.tmpdir"), CACHE_DIR_NAME, MODEL_VERSION)};
    }

    /**
     * 先写临时文件再移动，避免另一个进程读到写了一半的模型
     */
    private static void copyResource(String resource, Path dir, Path target) throws IOException {
        try (InputStream in = FaceModelResolver.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new FaceException(FaceCode.MODEL_NOT_FOUND,
                        "模块内置模型资源缺失: " + resource + "，请确认打包时未排除 *.onnx");
            }
            Path tmp = Files.createTempFile(dir, target.getFileName().toString(), ".tmp");
            try {
                Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
                try {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException atomicFailed) {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
            log.info("内置模型已解压: {} -> {}", resource, target);
        }
    }

    private static boolean isNonEmpty(Path path) {
        try {
            return Files.size(path) > 0;
        } catch (IOException e) {
            return false;
        }
    }

}
