package com.ceshi.app.vo;

import lombok.Data;

/**
 * 单帧姿态探测请求
 * <p>
 * 打卡采集期间，前端会把每一帧丢过来问一句"现在偏了多少度"，
 * 拿来判断用户是否已经"转出去再转回来"，好转完立刻收工，不必干等 10 秒。
 *
 * @author mengxiang
 */
@Data
public class FaceProbeVO {

    /**
     * 单帧人脸照片 base64（不含 {@code data:image/jpeg;base64,} 前缀）
     * <p>
     * 只会被用来算偏航比，不落库、不提特征、不比对底库。
     */
    private String image;

}
