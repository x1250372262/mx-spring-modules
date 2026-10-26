package com.ceshi.app.service;

import com.ceshi.app.vo.FaceEnrollVO;
import com.ceshi.app.vo.FaceProbeVO;
import com.ceshi.app.vo.FaceVerifyVO;
import com.mx.spring.dev.result.MxResult;

/**
 * 人脸考勤用户服务
 * <p>
 * 只做业务编排，人脸检测/提特征/比对全部委托给 {@code mx-spring-face} 模块，
 * 本类不直接接触 OpenCV。
 *
 * @author mengxiang
 */
public interface IFaceUserService {

    /**
     * 录入人脸
     * <p>
     * 接收一张正面照片，校验质量与姿态后提取特征入库；原始照片不保存。
     *
     * @param vo 姓名 + 照片 base64
     * @return 成功时返回主键与质量指标；失败时 {@code data} 为可直接展示的提示语
     */
    MxResult enroll(FaceEnrollVO vo);

    /**
     * 人脸验证（打卡）
     * <p>
     * 先做转头活体判定，再用回正的那一帧做 1:N 识别。
     *
     * @param vo 连拍帧 base64 数组
     * @return 成功时返回姓名与相似度；失败时 {@code data} 为可直接展示的提示语
     */
    MxResult verify(FaceVerifyVO vo);

    /**
     * 单帧姿态探测
     * <p>
     * 打卡采集期间由前端逐帧调用，只返回"这一帧有没有人、偏了多少"，
     * 用于判断“转出去再转回来”是否已经完成——转完了就立即结束采集，
     * 不必顶满 10 秒。
     * <p>
     * 只做一次 detect + 姿态推算，不提特征、不查底库、不落库，
     * 比 verify 轻一个量级。
     *
     * @param vo 单帧 base64
     * @return {@code {faceFound, yawRatio, score}}
     */
    MxResult probe(FaceProbeVO vo);

}
