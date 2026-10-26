# mx-spring-face

离线人脸识别能力模块。检测用 OpenCV 的 **YuNet**，特征与比对用 **SFace**，全部在本地完成，
不依赖任何云服务、不产生调用费用，模型许可为 Apache 2.0 / MIT，可商用。

模块本身不含 Web、数据库依赖，只暴露算法能力，供考勤打卡、门禁、人脸登录等业务组装。

## 能力边界（先看这一段）

- **没有活体检测**。只能回答"这两张脸是不是同一个人"，**无法区分真人与照片、手机翻拍、视频回放**。
  需要防伪请在业务层叠加活体方案。
- **不做 1:N 检索索引**。`match()` 是线性比对，靠纯 Java 余弦计算支撑；底库到十万级时请自行引入向量索引。
- 识别效果取决于照片质量。模块提供的质量校验（清晰度/亮度/人脸占比）是**准入闸门**，不是提升精度的手段。

## 快速开始

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-face</artifactId>
</dependency>
```

引入即自动装配，注入 `IFaceEngine` 使用：

```java
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final IFaceEngine faceEngine;

    /** 录脸：要求画面只有一张脸、质量达标 */
    public String enroll(byte[] photo) {
        FaceQuality quality = faceEngine.checkQuality(photo);
        if (!quality.isPass()) {
            throw new BizException(quality.getMessage());
        }
        FaceFeature feature = faceEngine.feature(photo);
        return Base64.getEncoder().encodeToString(feature.toBytes());
    }

    /** 打卡：1:N 识别 */
    public String punch(byte[] photo, List<FaceFeature> gallery) {
        FaceFeature probe = faceEngine.feature(photo);
        MatchResult result = faceEngine.match(probe, gallery);
        return result.isMatched() ? result.getBestRefId() : null;
    }
}
```

一张图要拿"框 + 质量 + 姿态"全部信息时，用 `analyze`，只解码一次：

```java
FaceAnalysis analysis = faceEngine.analyze(photo);
if (analysis.isMultiFace()) { /* 提示重拍 */ }
FaceAnalysis.FaceDetail face = analysis.largest();
```

> `FaceAnalysis.largest()` 取的是**面积最大**的一张脸。多脸严格模式下 `feature(byte[])` 会直接抛
> `MULTIPLE_FACES_DETECTED`，不会悄悄挑一个。

## 配置项

完整示例见 `src/main/resources/application-face-example.yml`。

| 配置 | 默认值 | 说明 |
|---|---|---|
| `mx.face.enabled` | `true` | 模块装配开关 |
| `mx.face.strict-single-face` | `true` | 多脸时 `feature(byte[])` 直接报错；`feature(image, box)` 不受影响 |
| `mx.face.max-image-pixels` | `100000000` | 解码前按图片头拦截超大图，防止原生内存被打爆；`0` 不限制 |
| `mx.face.pool-size` | `1` | 引擎实例数，每实例约 37MB（SFace 模型） |
| `mx.face.borrow-timeout` | `3000` | 借引擎的等待毫秒数，超时抛 `ENGINE_BUSY` |
| `mx.face.detector.max-side` | `1600` | 检测前最大边长，超限先等比缩小再检测，坐标自动还原；`0` 不限制 |
| `mx.face.detector.model` | 空 | 留空用 jar 内置模型，首次运行解压到 `~/.mx-face-models/<模型版本>/` |
| `mx.face.detector.score-threshold` | `0.9` | 检测置信度阈值 |
| `mx.face.recognizer.model` | 空 | 同上 |
| `mx.face.recognizer.cosine-threshold` | `0.363` | 同人判定阈值（OpenCV 官方建议值） |
| `mx.face.recognizer.min-gap` | `0.05` | 1:N 的 top1 与 top2 最小间隔，防"认错人" |
| `mx.face.quality.*` | 见示例 | 人脸占比、清晰度、亮度、检测置信度 |
| `mx.face.pose.yaw-threshold` | `0.3` | yawRatio 的绝对值小于该值视为正视 |

## 性能与并发

- **只有这些调用会占用引擎实例**：`detect` / `feature` / `analyze` / `checkQuality(byte[])`。
- **不占用引擎**：`compare` / `match`（纯 Java 余弦）、`checkQuality(byte[], FaceBox)`（纯图像算子）、
  `estimatePose`（纯几何计算）。它们不会被 `pool-size` 卡住。
- 需要连续使用同一引擎时（如"检测 → 提特征"），用 `FaceEnginePool.execute(...)` 把多步放进一次借出，
  避免每步各排一次队：

```java
FaceEnginePool pool = ...;
FaceBox box = pool.execute(engine -> {
    List<FaceBox> boxes = engine.detect(photo);
    return boxes.isEmpty() ? null : boxes.get(0);
});
```

- 比对走 `FaceSimilarity` 的纯 Java 余弦，与 OpenCV `FR_COSINE` 数学等价，省掉每次比对两次 Mat 分配 + 一次 JNI，
  1:N 底库越大收益越明显。

## 部署注意

- `org.openpnp:opencv` 自带 win/linux/macos 的原生库，**不支持 Alpine/musl**，容器请用 glibc 基础镜像。
- 内置模型首次使用会解压到 `~/.mx-face-models/<模型版本>/`；换模型时需同步修改
  `FaceModelResolver.MODEL_VERSION`，否则老机器会继续复用旧文件。
- `FaceDetectorYN` / `FaceRecognizerSF` 在 4.9 的 Java 绑定里**没有 `delete()`**，只有 `finalize()`，
  所以 `close()` 无法主动释放原生内存，只能等 GC。频繁重建引擎池（热部署、动态配置刷新）会让内存短时翻倍。
- JDK 已允许关闭 finalization（`--finalization=disabled`），若开启该参数，引擎关闭后原生内存将不再自动回收。

## 错误码

`FaceCode` 实现 `mx-spring-dev` 的 `ICode`：

| 码 | 枚举 | 含义 |
|---|---|---|
| FACE01 | `MODEL_NOT_FOUND` | 模型文件不存在/加载失败 |
| FACE02 | `INVALID_IMAGE` | 图片为空、无法解码、尺寸超限 |
| FACE03 | `NO_FACE_DETECTED` | 未检测到人脸 |
| FACE04 | `MULTIPLE_FACES_DETECTED` | 检测到多张人脸（严格模式） |
| FACE05 | `FEATURE_DIM_MISMATCH` | 特征为空或维度不一致 |
| FACE06 | `ENGINE_BUSY` | 引擎池繁忙或已关闭 |
| FACE07 | `ENGINE_ERROR` | 引擎运行异常 |
