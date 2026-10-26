package com.ceshi.app.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ceshi.app.config.FaceLivenessProperties;
import com.ceshi.app.face.FaceLivenessChecker;
import com.ceshi.app.mapper.IFaceUserMapper;
import com.ceshi.app.model.FaceUser;
import com.ceshi.app.service.IFaceUserService;
import com.ceshi.app.vo.FaceEnrollVO;
import com.ceshi.app.vo.FaceProbeVO;
import com.ceshi.app.vo.FaceVerifyVO;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.face.core.FaceAnalysis;
import com.mx.spring.face.core.FaceBox;
import com.mx.spring.face.core.FaceFeature;
import com.mx.spring.face.core.FacePose;
import com.mx.spring.face.core.FaceQuality;
import com.mx.spring.face.core.IFaceEngine;
import com.mx.spring.face.core.MatchResult;
import com.mx.spring.face.exception.FaceException;
import com.mx.spring.face.support.FaceEnginePool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 人脸考勤用户服务实现
 * <p>
 * 只有两条主链路：
 * <ul>
 *   <li><b>录入</b>：一张正脸照 → 质量和姿态把关 → 提 128 维特征落库（不存原图）</li>
 *   <li><b>打卡</b>：一串连拍帧 → 转头活体 → 挑回正的一帧 → 1:N 比对底库</li>
 * </ul>
 * 所有 OpenCV 相关计算都交给 {@code mx-spring-face}，本类只做业务编排与阈值判定。
 *
 * @author mengxiang
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class FaceUserServiceImpl implements IFaceUserService {

    /**
     * 当前特征模型版本
     * <p>
     * 与模块内置模型（YuNet 2023mar + SFace 2021dec）对应。SFace 的特征向量是模型特有的，
     * 升级模型后旧特征与新的不可比，必须靠这个版本号把需要重录的人筛出来。
     */
    private static final String MODEL_VERSION = "yunet-2023mar_sface-2021dec";

    /**
     * 录入时允许的最大偏航比
     * <p>
     * 比识别时用的 0.3 更严，因为<b>录入的照片决定了以后每次识别要比对的东西</b>：
     * 录进去一张侧脸，之后本人正脸来打卡分数会明显偏低（实测同一人正脸 0.78、侧脸只有 0.48）。
     * <p>
     * 0.15 对应偏转约 20 度（按 {@code yawRatio ≈ 0.39·sinθ} 换算），
     * 正常“正对镜头”都能满足；实测录入时被这个门槛拦下的都是明显歪头的照片。
     */
    private static final float ENROLL_MAX_YAW = 0.15f;

    /**
     * 判定“这张脸已经录过了”的余弦相似度下限
     * <p>
     * 实测同一个人不同照片（含角度差异较大的）：0.62~0.80；
     * 不同人之间最高只有 0.18。取 0.5 正好落在大间隔的正中间，两边都有充足余量。
     */
    private static final double DUPLICATE_SCORE = 0.5D;

    private final IFaceEngine faceEngine;

    private final IFaceUserMapper faceUserMapper;

    private final FaceLivenessProperties liveness;

    // ---------------------------------------------------------------- 录入

    /**
     * 录入：校验入参 → 质量/姿态把关 → 查重 → 提特征落库
     * <p>
     * 把关顺序是“先便宜后贵”：人脸数量、质量、姿态都是轻量判定，先把不合格的图挡掉，
     * 最后才做一次特征提取（相对耗时）。
     */
    @Override
    public MxResult enroll(FaceEnrollVO vo) {
        // ---- 1. 入参：姓名必填，照片要能解出来 ----
        String name = StrUtil.trim(vo.getName());
        if (StrUtil.isBlank(name)) {
            return MxResult.failData("姓名不能为空");
        }
        byte[] image = decodeImage(vo.getImage());
        if (image == null || image.length == 0) {
            return MxResult.failData("图片数据格式错误，请重新拍摄");
        }

        FaceAnalysis analysis;
        try {
            analysis = faceEngine.analyze(image);
        } catch (FaceException e) {
            log.warn("录入时图片解析失败：{}", e.getMessage());
            return MxResult.failData("图片无法识别，请重新拍摄");
        }

        // ---- 2. 人脸数量：没人脸或不止一张都不能录，否则底库里的特征归属就是错的 ----
        if (analysis.isNoFace()) {
            return MxResult.failData("没有检测到人脸，请正对摄像头");
        }
        if (analysis.isMultiFace()) {
            return MxResult.failData("画面中有多张人脸，请确保画面里只有一人");
        }

        FaceAnalysis.FaceDetail detail = analysis.largest();
        // ---- 3. 质量：清晰度/亮度/人脸占比，不合格的照片会让以后的每次打卡都偏低分 ----
        FaceQuality quality = detail.getQuality();
        if (quality == null || !quality.isPass()) {
            String msg = quality == null ? null : quality.getMessage();
            return MxResult.failData(StrUtil.blankToDefault(msg, "照片质量不合格，请重新拍摄"));
        }

        FacePose pose = detail.getPose();
        if (pose == null) {
            return MxResult.failData("无法判断人脸姿态，请正对摄像头");
        }
        // ---- 4. 姿态：录入照片决定了以后要比对什么，侧脸入库会直接拉低本人正脸打卡的分数 ----
        if (Math.abs(pose.getYawRatio()) > ENROLL_MAX_YAW) {
            return MxResult.failData("请正对镜头，不要侧脸");
        }

        FaceFeature feature;
        try {
            feature = faceEngine.feature(image, detail.getBox());
        } catch (FaceException e) {
            log.warn("录入时特征提取失败：{}", e.getMessage());
            return MxResult.failData("照片无法提取特征，请重新拍摄");
        }
        if (feature.dim() != 128) {
            log.error("特征维度异常：期望 128，实际 {}", feature.dim());
            return MxResult.failData("特征维度异常，请检查模型文件");
        }

        String id = StrUtil.blankToDefault(StrUtil.trim(vo.getId()), IdUtil.fastSimpleUUID());
        long now = System.currentTimeMillis();
        FaceUser existing = faceUserMapper.selectById(id);

        // ---- 5. 查重：只拦“新增”，重新录入（id 已存在）不查 ----
        // 同一个人录成两条会直接把人锁死：两条特征一模一样，1:N 比对时 top1 和 top2 同分，
        // gap=0 被判成“不可信”，这个人从此无论怎么刷都过不了。
        // 所以新增（且在库里还没有这个人）时，先跟底库比一下，是同一个人就拦下来。
        if (existing == null) {
            FaceUser duplicated = findDuplicate(feature, id);
            if (duplicated != null) {
                log.warn("拦截重复录入：新 id={}，已拥有者 id={}, name={}",
                        id, duplicated.getId(), duplicated.getName());
                return MxResult.failData("这张脸已经录入过了（姓名："
                        + duplicated.getName() + "），请勿重复录入");
            }
        }

        // ---- 6. 落库：只存特征（512 字节）+ 当时的质量指标，原图用完即丢 ----
        FaceUser user = FaceUser.builder()
                .id(id)
                .name(name)
                .feature(feature.toBytes())
                .featureDim(feature.dim())
                .modelVersion(MODEL_VERSION)
                .blurScore(quality.getBlurScore())
                .brightness(quality.getBrightness())
                .faceRatio(quality.getFaceRatio())
                .yawRatio(pose.getYawRatio())
                .imageBytes(image.length)
                // 重新录入时保留原始录入时间，只更新修改时间
                .createTime(existing != null && existing.getCreateTime() != null ? existing.getCreateTime() : now)
                .lastModifyTime(now)
                .build();

        if (existing == null) {
            faceUserMapper.insert(user);
        } else {
            faceUserMapper.updateById(user);
        }
        log.info("人脸录入成功：id={}, name={}, blur={}, yaw={}, bytes={}",
                id, name, quality.getBlurScore(), pose.getYawRatio(), user.getFeature().length);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("name", name);
        data.put("message", existing == null ? "录入成功" : "已更新");
        data.put("blurScore", quality.getBlurScore());
        data.put("brightness", quality.getBrightness());
        data.put("faceRatio", quality.getFaceRatio());
        data.put("yawRatio", pose.getYawRatio());
        return MxResult.okData(data);
    }

    // ---------------------------------------------------------------- 验证

    /**
     * 打卡：解码帧 → 转头活体 → 挑回正帧 → 提特征 → 1:N 比对
     * <p>
     * 活体开启时「回正帧」由 {@code FaceLivenessChecker} 选出来；
     * 关闭时退化成「从所有帧里挑一张质量过关的」，两条路最终都走到 {@link #matchAgainstGallery(FaceFeature)}。
     */
    @Override
    public MxResult verify(FaceVerifyVO vo) {
        // ---- 1. 收集帧：单帧字段只用于兼容老客户端 ----
        List<String> rawFrames = vo.getFrames();
        if (CollUtil.isEmpty(rawFrames)) {
            // 兼容只传单张的老客户端
            if (StrUtil.isBlank(vo.getImage())) {
                return MxResult.failData("请上传人脸照片");
            }
            rawFrames = Collections.singletonList(vo.getImage());
        }

        List<byte[]> images = new ArrayList<>(rawFrames.size());
        // 单帧解不出来不报错，直接丢掉：采集时手抖/拖影很常见，只要还有其它好帧就不该整单失败
        for (String raw : rawFrames) {
            byte[] bytes = decodeImage(raw);
            if (bytes != null && bytes.length > 0) {
                images.add(bytes);
            }
        }
        if (images.isEmpty()) {
            return MxResult.failData("图片数据格式错误，请重新拍摄");
        }

        FaceLivenessChecker.Frame target;
        // ---- 2. 活体 + 选帧 ----
        if (liveness.isEnabled()) {
            // 注意：这里不因“只有一帧”而跳过活体。
            // 单帧可以被构造请求直接拿来刷，等于把“挡照片”整道门拆了；
            // 帧数不够就该走下面的“拍摄帧数不足”，这正是 FaceLivenessChecker 的第一条判据。
            // 逐帧只看“人脸在哪、偏了多少”，不做质量校验（转头过程本来就允许轻微模糊）
            List<FaceLivenessChecker.Frame> frames = analyzeFrames(images);
            FaceLivenessChecker.Result live = FaceLivenessChecker.check(frames, liveness);
            if (!live.isPass()) {
                log.info("活体检测未通过：{}（总帧 {}，有效 {}，偏转变化 {}（最大 {}），倾角变化 {}）",
                        live.getMessage(), live.getTotalFrames(), live.getValidFrames(),
                        live.getTurnRange(), live.getMaxTurn(), live.getTiltRange());
                return MxResult.failData(live.getMessage());
            }
            target = pickUsableFrame(live.getCandidates());
        } else {
            // 活体关闭：退化为"从所有帧里挑一张质量过关的"
            target = pickUsableFrame(analyzeFrames(images));
        }

        if (target == null || target.getBox() == null) {
            return MxResult.failData("没有检测到人脸，请正对摄像头");
        }

        // ---- 3. 提特征 + 比对：只给选中的那一帧提一次特征 ----
        FaceFeature probe;
        try {
            probe = faceEngine.feature(target.getImage(), target.getBox());
        } catch (FaceException e) {
            log.warn("验证时特征提取失败：{}", e.getMessage());
            return MxResult.failData("照片无法提取特征，请重新拍摄");
        }

        return matchAgainstGallery(probe);
    }

    // ---------------------------------------------------------------- 探针

    /**
     * 单帧姿态探针（采集期间逐帧调）
     * <p>
     * 只做一次 detect + 几何推算姿态，不提特征、不查库、不落库，比 verify 轻一个量级。
     * 目的只有一个：告诉前端“这一帧偏了多少”，好转回正脸就立即结束采集。
     */
    @Override
    public MxResult probe(FaceProbeVO vo) {
        byte[] image = decodeImage(vo.getImage());
        if (image == null || image.length == 0) {
            return MxResult.failData("图片数据格式错误");
        }

        Map<String, Object> data = new LinkedHashMap<>();
        try {
            List<FaceBox> boxes = faceEngine.detect(image);
            if (CollUtil.isEmpty(boxes)) {
                data.put("faceFound", false);
                return MxResult.okData(data);
            }
            FaceBox box = boxes.get(0);
            // detect 已按面积降序返回，取第一张即画面中最大的脸；探针只关心主主体，不做多脸拦截
            FacePose pose = faceEngine.estimatePose(box);
            data.put("faceFound", true);
            data.put("yawRatio", pose == null ? 0f : pose.getYawRatio());
            data.put("score", box.getScore());
            return MxResult.okData(data);
        } catch (FaceException e) {
            // 采集过程中手抖、拖影导致单帧解不出来很常见，不该当成接口错误报给前端
            log.debug("探针分析失败：{}", e.getMessage());
            data.put("faceFound", false);
            return MxResult.okData(data);
        }
    }

    /**
     * 与全量底库做 1:N 比对
     * <p>
     * 100 人规模下全表约 60KB，每次请求都查库也只有 1~3ms，
     * 因此不做内存缓存——避免"改了库但缓存没刷"导致的人脸对不上。
     */
    private MxResult matchAgainstGallery(FaceFeature probe) {
        List<FaceUser> users = faceUserMapper.selectList(
                Wrappers.<FaceUser>lambdaQuery()
                        .select(FaceUser::getId, FaceUser::getName, FaceUser::getFeature));
        if (CollUtil.isEmpty(users)) {
            return MxResult.failData("系统还没有录入任何人脸，请先录入");
        }

        List<FaceFeature> gallery = new ArrayList<>(users.size());
        for (FaceUser user : users) {
            if (user.getFeature() == null || user.getFeature().length == 0) {
                continue;
            }
            try {
                // refId 存 userId，命中后用 getBestRefId() 就能定位到人
                gallery.add(FaceFeature.fromBytes(user.getFeature(), user.getId()));
            } catch (FaceException e) {
                log.warn("人脸特征解析失败，已跳过：userId={}, reason={}", user.getId(), e.getMessage());
            }
        }
        if (gallery.isEmpty()) {
            return MxResult.failData("系统还没有录入任何人脸，请先录入");
        }

        MatchResult match = faceEngine.match(probe, gallery);
        if (!match.isMatched()) {
            log.info("人脸验证未通过：bestScore={}, secondScore={}, gap={}, gallery={}",
                    match.getBestScore(), match.getSecondScore(), match.getGap(), gallery.size());
            return MxResult.failData("未识别到已录入人员，请重试");
        }

        String userId = match.getBestRefId();
        String userName = users.stream()
                .filter(u -> userId != null && userId.equals(u.getId()))
                .map(FaceUser::getName)
                .findFirst()
                .orElse("");

        log.info("人脸验证通过：userId={}, name={}, score={}, gap={}",
                userId, userName, match.getBestScore(), match.getGap());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("ok", true);
        data.put("message", "打卡成功");
        data.put("userId", userId);
        data.put("name", userName);
        data.put("score", match.getBestScore());
        data.put("secondScore", match.getSecondScore());
        data.put("gap", match.getGap());
        data.put("gallerySize", match.getGallerySize());
        data.put("time", System.currentTimeMillis());
        return MxResult.okData(data);
    }

    // ---------------------------------------------------------------- 内部工具

    /**
     * 找出底库里与这张脸是同一个人、且 id 不同的那条记录
     * <p>
     * 只用于录入阶段。命中说明管理员把同一个人录了两次，必须拦下来——
     * 否则两条一模一样的特征会让 1:N 比对的 top1/top2 同分，gap 归零，
     * 这个人之后的每一次验证都会被当成“不可信”而拒绝。
     *
     * @param feature   新提取的特征
     * @param selfId    当前要写入的 id，比对时排除自己（否则重新录入会被自己拦住）
     * @return 命中的人；没命中返回 null
     */
    private FaceUser findDuplicate(FaceFeature feature, String selfId) {
        List<FaceUser> others = faceUserMapper.selectList(
                Wrappers.<FaceUser>lambdaQuery()
                        .select(FaceUser::getId, FaceUser::getName, FaceUser::getFeature)
                        .ne(FaceUser::getId, selfId));
        if (CollUtil.isEmpty(others)) {
            return null;
        }

        List<FaceFeature> gallery = new ArrayList<>(others.size());
        Map<String, FaceUser> byId = new LinkedHashMap<>();
        for (FaceUser other : others) {
            if (other.getFeature() == null || other.getFeature().length == 0) {
                continue;
            }
            try {
                gallery.add(FaceFeature.fromBytes(other.getFeature(), other.getId()));
                byId.put(other.getId(), other);
            } catch (FaceException e) {
                log.warn("人脸特征解析失败，已跳过：userId={}, reason={}", other.getId(), e.getMessage());
            }
        }
        if (gallery.isEmpty()) {
            return null;
        }

        MatchResult match = faceEngine.match(feature, gallery);
        if (match.getBestScore() < DUPLICATE_SCORE) {
            return null;
        }
        return byId.get(match.getBestRefId());
    }

    /**
     * 逐帧分析：只在"借出一次引擎"内完成，避免每帧都去排队借一次
     * <p>
     * 每帧只做 detect + 姿态推算，不做质量校验——转头过程中脸部轻微移动/模糊是正常的，
     * 用入库级质量标准去卡会大面积误杀。质量校验只为最终要提特征的那一帧做。
     */
    private List<FaceLivenessChecker.Frame> analyzeFrames(List<byte[]> images) {
        if (faceEngine instanceof FaceEnginePool pool) {
            return pool.execute(engine -> doAnalyzeFrames(engine, images));
        }
        return doAnalyzeFrames(faceEngine, images);
    }

    private List<FaceLivenessChecker.Frame> doAnalyzeFrames(IFaceEngine engine, List<byte[]> images) {
        List<FaceLivenessChecker.Frame> frames = new ArrayList<>(images.size());
        for (int i = 0; i < images.size(); i++) {
            byte[] image = images.get(i);
            try {
                List<FaceBox> boxes = engine.detect(image);
                if (boxes == null || boxes.isEmpty()) {
                    frames.add(FaceLivenessChecker.Frame.miss(i));
                    continue;
                }
                FaceBox box = boxes.get(0);
                FacePose pose = engine.estimatePose(box);
                frames.add(FaceLivenessChecker.Frame.builder()
                        .index(i)
                        .faceFound(true)
                        .image(image)
                        .box(box)
                        .yawRatio(pose == null ? 0f : pose.getYawRatio())
                        .eyeTilt(FaceLivenessChecker.eyeTilt(box))
                        .detectScore(box.getScore())
                        .build());
            } catch (FaceException e) {
                // 单帧解码失败不该让整次验证失败：当成"这一帧没拍到脸"即可
                log.debug("第 {} 帧分析失败：{}", i, e.getMessage());
                frames.add(FaceLivenessChecker.Frame.miss(i));
            }
        }
        return frames;
    }

    /**
     * 从候选帧里挑一帧能用来提特征的
     * <p>
     * 候选帧已经按检测置信度降序排好，这里逐个做质量校验，
     * 取第一张通过的；全都不通过时退回第一张，让后续提特征去暴露具体问题。
     */
    private FaceLivenessChecker.Frame pickUsableFrame(List<FaceLivenessChecker.Frame> candidates) {
        if (CollUtil.isEmpty(candidates)) {
            return null;
        }
        FaceLivenessChecker.Frame fallback = null;
        for (FaceLivenessChecker.Frame frame : candidates) {
            if (frame == null || !frame.isFaceFound() || frame.getImage() == null) {
                continue;
            }
            if (fallback == null) {
                fallback = frame;
            }
            FaceQuality quality = faceEngine.checkQuality(frame.getImage(), frame.getBox());
            if (quality != null && quality.isPass()) {
                return frame;
            }
        }
        return fallback;
    }

    /**
     * base64 解码
     * <p>
     * 容错处理 {@code data:image/jpeg;base64,} 前缀：约定上传纯 base64，
     * 但前端不同封装偶尔会把整个 dataURL 丢过来，这里一并兼容，避免白跑一次。
     */
    private byte[] decodeImage(String base64) {
        if (StrUtil.isBlank(base64)) {
            return null;
        }
        String raw = base64.trim();
        if (raw.startsWith("data:")) {
            int comma = raw.indexOf(',');
            if (comma < 0) {
                return null;
            }
            raw = raw.substring(comma + 1);
        }
        try {
            return Base64.getDecoder().decode(raw);
        } catch (IllegalArgumentException e) {
            log.warn("base64 解码失败：{}", e.getMessage());
            return null;
        }
    }

}
