package com.ceshi.app.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.ByteArrayTypeHandler;

import java.io.Serial;
import java.io.Serializable;

/**
 * mx_face_user
 * <p>
 * 人脸考勤用户表：一个人一行，只存 128 维特征（512 字节），不存原始照片。
 * <p>
 * 为什么单独建表而不是在 {@code mx_security_user} 上加字段：
 * <ul>
 *   <li>特征有"重新录入"和"换模型后重录"的生命周期，混在用户表里不好管理</li>
 *   <li>以后如果要支持一个人多张特征（戴眼镜 / 不戴眼镜各一张），单表结构天然可扩展</li>
 * </ul>
 *
 * @author mengxiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(FaceUser.TABLE_NAME)
public class FaceUser implements Serializable {

    public static final String TABLE_NAME = "mx_face_user";
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /**
     * 姓名
     */
    @TableField(value = Fields.NAME)
    private java.lang.String name;

    /**
     * 人脸特征：128 维 float32 小端序，固定 512 字节
     * <p>
     * 用 {@link ByteArrayTypeHandler} 显式绑定，避免全局 typeHandler 配置变化时
     * byte[] 被当成 BLOB 或字符串处理导致特征读出来是脏数据。
     * <p>
     * 还原方式：{@code FaceFeature.fromBytes(feature, id)}
     */
    @TableField(value = Fields.FEATURE, typeHandler = ByteArrayTypeHandler.class)
    private byte[] feature;

    /**
     * 特征维度，用于识别特征格式是否与当前模型匹配
     */
    @TableField(value = Fields.FEATURE_DIM)
    private java.lang.Integer featureDim;

    /**
     * 录入时的模型版本
     * <p>
     * 换模型（YuNet / SFace 升级）后旧特征不可再用，靠这个字段把需要重录的人筛出来。
     */
    @TableField(value = Fields.MODEL_VERSION)
    private java.lang.String modelVersion;

    /**
     * 录入时清晰度（拉普拉斯方差，人脸区域缩到 128x128 后计算）
     */
    @TableField(value = Fields.BLUR_SCORE)
    private java.lang.Float blurScore;

    /**
     * 录入时平均亮度 0-255
     */
    @TableField(value = Fields.BRIGHTNESS)
    private java.lang.Float brightness;

    /**
     * 录入时人脸框宽度占整图宽度的比例
     */
    @TableField(value = Fields.FACE_RATIO)
    private java.lang.Float faceRatio;

    /**
     * 录入时偏航比：正脸接近 0，越大说明越侧脸
     */
    @TableField(value = Fields.YAW_RATIO)
    private java.lang.Float yawRatio;

    /**
     * 录入时原图字节数（仅记录，不存图）
     */
    @TableField(value = Fields.IMAGE_BYTES)
    private java.lang.Integer imageBytes;

    /**
     * 录入时间（毫秒时间戳）
     */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;

    /**
     * 最后修改时间（毫秒时间戳）
     */
    @TableField(value = Fields.LAST_MODIFY_TIME)
    private java.lang.Long lastModifyTime;


    public static class Fields {
        public static final String ID = "id";
        public static final String NAME = "name";
        public static final String FEATURE = "feature";
        public static final String FEATURE_DIM = "feature_dim";
        public static final String MODEL_VERSION = "model_version";
        public static final String BLUR_SCORE = "blur_score";
        public static final String BRIGHTNESS = "brightness";
        public static final String FACE_RATIO = "face_ratio";
        public static final String YAW_RATIO = "yaw_ratio";
        public static final String IMAGE_BYTES = "image_bytes";
        public static final String CREATE_TIME = "create_time";
        public static final String LAST_MODIFY_TIME = "last_modify_time";
    }

}
