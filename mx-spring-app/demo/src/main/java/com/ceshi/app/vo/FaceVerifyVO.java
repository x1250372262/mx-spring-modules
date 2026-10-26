package com.ceshi.app.vo;

import lombok.Data;

import java.util.List;

/**
 * 人脸验证请求
 *
 * @author mengxiang
 */
@Data
public class FaceVerifyVO {

    /**
     * 连拍帧 base64 数组（不含 {@code data:image/jpeg;base64,} 前缀）
     * <p>
     * 前端一次上传 8 帧、间隔约 120ms，覆盖"转出去再转回来"的完整过程。
     * 有值时走转头活体检测，识别用的是其中"回正"的那一帧。
     */
    private List<String> frames;

    /**
     * 单帧 base64，兼容老客户端
     * <p>
     * 仅在 {@link #frames} 为空时使用。注意：单帧无法判定活体，
     * 活体开启时这种请求会被当作"帧数不足"拒绝。
     */
    private String image;

    /**
     * 前端带来的员工号，当前不参与识别
     * <p>
     * 保留字段是为了前端不用改 payload，等以后要做"先输工号再刷脸"的 1:1 模式时直接可用。
     */
    private String employeeId;

}
