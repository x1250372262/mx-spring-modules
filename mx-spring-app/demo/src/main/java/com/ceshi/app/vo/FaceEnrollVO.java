package com.ceshi.app.vo;

import lombok.Data;

/**
 * 人脸录入请求
 *
 * @author mengxiang
 */
@Data
public class FaceEnrollVO {

    /**
     * 主键，可选
     * <p>
     * 不传时由后端生成；传了且已存在则视为"重新录入"，覆盖旧特征。
     * 重新录入场景下建议传，避免同一个人被录成两条。
     */
    private String id;

    /**
     * 姓名，必填
     */
    private String name;

    /**
     * 人脸照片 base64（不含 {@code data:image/jpeg;base64,} 前缀）
     */
    private String image;

}
