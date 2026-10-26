package com.ceshi.app.controller;

import com.ceshi.app.service.IFaceUserService;
import com.ceshi.app.vo.FaceEnrollVO;
import com.ceshi.app.vo.FaceProbeVO;
import com.ceshi.app.vo.FaceVerifyVO;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.annotation.NoLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 人脸考勤业务接口（录入 + 打卡）
 * <p>
 * 完整路径为 {@code /mx/demo/face/user/*}（由 controller 包的 {@code @MxRequestMapping} 拼上前缀）。
 * <p>
 * 只保留「录入人脸」「人脸打卡」两条主链路，外加打卡采集期间用的单帧探针；
 * 三个接口都收 JSON + base64，前端 H5 可以直接调。
 *
 * @author mengxiang
 */
@MxRestController
@RequestMapping("/face/user")
@NoLogin
@RequiredArgsConstructor
public class FaceUserController {

    private final IFaceUserService faceUserService;

    /**
     * 录入人脸
     * <p>
     * 请求体：<pre>
     * { "name": "张三", "image": "base64...", "id": "可选，传了就是重新录入" }
     * </pre>
     * 原始照片不会被保存，只落 512 字节特征。
     */
    @PostMapping("/enroll")
    public MxResult enroll(@RequestBody FaceEnrollVO vo) {
        return faceUserService.enroll(vo);
    }

    /**
     * 人脸验证（打卡）
     * <p>
     * 请求体：<pre>
     * { "frames": ["base64帧1", "base64帧2", ...] }
     * </pre>
     * 前端最长连拍 10 秒，一旦“转出去又转回来”就提前结束采集；
     * 服务端先判转头活体，再用回正的那一帧识别。
     *
     * @return 命中时 {@code data} 里带 userId / name / score / gap，可直接用来展示打卡结果
     */
    @PostMapping("/verify")
    public MxResult verify(@RequestBody FaceVerifyVO vo) {
        return faceUserService.verify(vo);
    }

    /**
     * 单帧姿态探测（采集期间逐帧调）
     * <p>
     * 请求体：<pre>
     * { "image": "base64..." }
     * </pre>
     * 只回 {@code {faceFound, yawRatio}}，不提特征、不查库。
     * 前端靠它判断“现在是不是已经转回来了”，转回来就立刻收工，
     * 不必干等到 10 秒上限。
     */
    @PostMapping("/probe")
    public MxResult probe(@RequestBody FaceProbeVO vo) {
        return faceUserService.probe(vo);
    }

}
