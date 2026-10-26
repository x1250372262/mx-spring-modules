package com.mx.spring.face.support;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.config.FaceConfig;
import com.mx.spring.face.core.FaceAnalysis;
import com.mx.spring.face.core.FaceBox;
import com.mx.spring.face.core.FaceFeature;
import com.mx.spring.face.core.FacePose;
import com.mx.spring.face.core.FaceQuality;
import com.mx.spring.face.core.IFaceEngine;
import com.mx.spring.face.core.MatchResult;
import com.mx.spring.face.core.impl.OpenCvFaceEngine;
import com.mx.spring.face.exception.FaceException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 人脸识别引擎池
 * <p>
 * {@link OpenCvFaceEngine} 非线程安全，本类通过对象池提供并发安全的使用方式。
 * <p>
 * 池大小由 {@code mx.face.pool-size} 控制：每个引擎实例常驻约 37MB（SFace 模型），
 * 默认 1 时等价于串行处理。考勤场景 QPS 很低，保持 1 即可；确有并发压力再调大，
 * 代价是内存按倍数增长。
 * <p>
 * <b>只有真正需要引擎的方法才会排队</b>：
 * <ul>
 *     <li>占用引擎：{@code detect} / {@code feature} / {@code analyze} / {@code checkQuality(byte[])}</li>
 *     <li>不占引擎：{@code compare} / {@code match}（纯 Java 余弦）、
 *     {@code checkQuality(byte[], FaceBox)}（纯图像算子）、{@code estimatePose}（纯几何计算）</li>
 * </ul>
 * 后一组即使 {@code pool-size=1} 也不会被其他请求阻塞。
 *
 * @author mengxiang
 */
@Slf4j
public class FaceEnginePool implements IFaceEngine, AutoCloseable {

    private final FaceConfig config;

    private final BlockingQueue<OpenCvFaceEngine> queue;

    private final List<OpenCvFaceEngine> engines;

    /**
     * 关停标志。关闭后不再允许借出，归还的实例也不再回队，
     * 避免出现"拿到一个已经 close 的引擎"这种半关闭状态。
     */
    private volatile boolean closed = false;

    public FaceEnginePool(FaceConfig config) {
        this.config = config;
        int size = Math.max(1, config.getPoolSize());
        this.engines = new ArrayList<>(size);
        this.queue = new LinkedBlockingQueue<>(size);
        for (int i = 0; i < size; i++) {
            OpenCvFaceEngine engine = new OpenCvFaceEngine(config);
            engines.add(engine);
            queue.add(engine);
        }
        log.info("人脸识别引擎池初始化完成，poolSize={}", size);
    }

    /**
     * 引擎操作回调
     */
    @FunctionalInterface
    private interface EngineAction<T> {
        T run(OpenCvFaceEngine engine);
    }

    /**
     * 借出一个引擎实例执行一段自定义逻辑，结束后自动归还
     * <p>
     * 适合"检测 + 提特征"这类需要连续使用同一引擎的流程：现在只需排队一次，
     * 而不是每个方法各排队一次（{@code pool-size=1} 时能显著降低等待与 {@code ENGINE_BUSY} 的概率）。
     * <p>
     * <b>注意</b>：{@code action} 内部不要再调用本池的 {@code detect}/{@code feature} 等方法，
     * 那会二次借出实例；池里只有 1 个实例时会等到超时并抛 {@code ENGINE_BUSY}（自锁）。
     *
     * @param action 在引擎上执行的逻辑，入参就是当前借出的引擎
     * @return action 的返回值
     */
    public <T> T execute(Function<IFaceEngine, T> action) {
        Objects.requireNonNull(action, "action 不能为空");
        return withEngine(action::apply);
    }

    /**
     * 借出引擎执行操作，结束后归还
     */
    private <T> T withEngine(EngineAction<T> action) {
        OpenCvFaceEngine engine = borrow();
        try {
            return action.run(engine);
        } finally {
            release(engine);
        }
    }

    private OpenCvFaceEngine borrow() {
        if (closed) {
            throw new FaceException(FaceCode.ENGINE_BUSY, "人脸识别引擎已关闭");
        }
        try {
            OpenCvFaceEngine engine = queue.poll(config.getBorrowTimeout(), TimeUnit.MILLISECONDS);
            if (engine == null) {
                throw new FaceException(FaceCode.ENGINE_BUSY);
            }
            return engine;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FaceException(FaceCode.ENGINE_BUSY);
        }
    }

    /**
     * 归还引擎：已关停时不回队，避免后续请求拿到失效实例
     */
    private void release(OpenCvFaceEngine engine) {
        if (!closed) {
            queue.offer(engine);
        }
    }

    @Override
    public List<FaceBox> detect(byte[] image) {
        return withEngine(e -> e.detect(image));
    }

    @Override
    public FaceFeature feature(byte[] image) {
        return withEngine(e -> e.feature(image));
    }

    @Override
    public FaceFeature feature(byte[] image, FaceBox box) {
        return withEngine(e -> e.feature(image, box));
    }

    @Override
    public FaceAnalysis analyze(byte[] image) {
        return withEngine(e -> e.analyze(image));
    }

    @Override
    public FaceQuality checkQuality(byte[] image) {
        return withEngine(e -> e.checkQuality(image));
    }

    @Override
    public FaceQuality checkQuality(byte[] image, FaceBox box) {
        // 只用通用图像算子，不依赖引擎实例，因此不占池
        return FaceQualityChecker.check(image, box, config);
    }

    @Override
    public double compare(FaceFeature a, FaceFeature b) {
        // 纯 Java 余弦，不占池
        return FaceSimilarity.cosine(a, b);
    }

    @Override
    public MatchResult match(FaceFeature probe, Collection<FaceFeature> gallery) {
        // 纯 Java 比对，1:N 再大也不占用引擎
        return FaceMatcher.match(probe, gallery, config.getRecognizer());
    }

    @Override
    public FacePose estimatePose(FaceBox box) {
        // 纯几何计算，不占池
        return FacePoseCalculator.estimate(box, config.getPose());
    }

    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        for (OpenCvFaceEngine engine : engines) {
            engine.close();
        }
        engines.clear();
        queue.clear();
        log.info("人脸识别引擎池已关闭");
    }

}
