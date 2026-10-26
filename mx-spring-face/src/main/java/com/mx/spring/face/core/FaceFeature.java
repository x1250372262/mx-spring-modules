package com.mx.spring.face.core;

import com.mx.spring.face.code.FaceCode;
import com.mx.spring.face.exception.FaceException;
import lombok.Builder;
import lombok.Data;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * 人脸特征（SFace 输出，128 维 float）
 *
 * @author mengxiang
 */
@Data
@Builder
public class FaceFeature {

    /**
     * 特征向量
     */
    private float[] data;

    /**
     * 业务归属标识（如用户id、模板id），
     * 便于 1:N 匹配命中后直接定位到来源，不参与计算
     */
    private String refId;

    /**
     * 特征维度
     */
    public int dim() {
        return data == null ? 0 : data.length;
    }

    /**
     * 序列化为字节数组（float32 小端），便于直接存库
     */
    public byte[] toBytes() {
        if (data == null) {
            return new byte[0];
        }
        ByteBuffer buffer = ByteBuffer.allocate(data.length * Float.BYTES).order(ByteOrder.LITTLE_ENDIAN);
        for (float v : data) {
            buffer.putFloat(v);
        }
        return buffer.array();
    }

    /**
     * 从字节数组还原特征
     *
     * @param raw  {@link #toBytes()} 产出的字节数组
     * @param refId 业务归属标识，可为 null
     */
    public static FaceFeature fromBytes(byte[] raw, String refId) {
        if (raw == null || raw.length == 0 || raw.length % Float.BYTES != 0) {
            throw new FaceException(FaceCode.FEATURE_DIM_MISMATCH, "人脸特征字节长度非法: " + (raw == null ? 0 : raw.length));
        }
        ByteBuffer buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
        float[] data = new float[raw.length / Float.BYTES];
        for (int i = 0; i < data.length; i++) {
            data[i] = buffer.getFloat();
        }
        return FaceFeature.builder().data(data).refId(refId).build();
    }

}
