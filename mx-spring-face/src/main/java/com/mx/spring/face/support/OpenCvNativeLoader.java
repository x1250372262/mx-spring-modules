package com.mx.spring.face.support;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.exception.FaceException;
import lombok.extern.slf4j.Slf4j;
import org.opencv.core.Core;

/**
 * OpenCV 原生库加载器
 * <p>
 * {@code org.openpnp:opencv} 把 win/linux/macos 各架构的原生库都打进了同一个 jar，
 * 需在首次使用前调用 {@code nu.pattern.OpenCV.loadLocally()} 解压并加载。
 * <p>
 * 加载成功后 OpenCV 版本可通过 {@link Core#VERSION} 读取。
 *
 * @author mengxiang
 */
@Slf4j
public final class OpenCvNativeLoader {

    private static volatile boolean loaded = false;

    private OpenCvNativeLoader() {
    }

    /**
     * 确保原生库已加载，幂等。由引擎构造函数调用
     *
     * @throws FaceException 原生库加载失败
     */
    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        try {
            nu.pattern.OpenCV.loadLocally();
            log.info("OpenCV 原生库加载完成，version={}", Core.VERSION);
            loaded = true;
        } catch (Throwable e) {
            // 某些环境已单独安装 OpenCV，可依赖其自身加载机制，这里不直接判定失败
            log.warn("OpenCV 原生库显式加载失败，尝试依赖 OpenCV 自身加载机制", e);
            try {
                String version = Core.VERSION;
                log.info("OpenCV 自身加载成功，version={}", version);
                loaded = true;
            } catch (Throwable t) {
                throw new FaceException(FaceCode.ENGINE_ERROR, "OpenCV 原生库加载失败，请确认运行环境架构受支持", t);
            }
        }
    }

}
