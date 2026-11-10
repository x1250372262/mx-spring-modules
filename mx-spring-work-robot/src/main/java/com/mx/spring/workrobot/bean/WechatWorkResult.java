package com.mx.spring.workrobot.bean;

import com.mx.spring.dev.support.json.JSONObject;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 企业微信机器人消息发送结果
 */
@Data
@NoArgsConstructor
public class WechatWorkResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 错误码，0表示成功
     */
    private String errCode;

    /**
     * 错误信息
     */
    private String errMsg;

    /**
     * 文件上传接口返回的media_id
     */
    private String mediaId;

    /**
     * 文件上传接口返回的文件类型
     */
    private String type;

    /**
     * 文件上传接口返回的创建时间戳
     */
    private String createdAt;

    /**
     * 是否为本地错误（参数校验/网络异常/响应解析失败等非企业微信接口返回的错误）。
     * 由 {@link #error(String, String)} 工厂方法置为 true，企业微信协议返回结果保持 false。
     */
    private boolean localError;

    public static WechatWorkResult from(JSONObject jsonObject) {
        WechatWorkResult result = new WechatWorkResult();
        result.setErrCode(jsonObject.getStr("errcode"));
        result.setErrMsg(jsonObject.getStr("errmsg"));
        result.setMediaId(jsonObject.getStr("media_id"));
        result.setType(jsonObject.getStr("type"));
        result.setCreatedAt(jsonObject.getStr("created_at"));
        return result;
    }

    /**
     * 构造一个本地错误结果（非企业微信返回，用于参数校验/网络异常等）
     *
     * @param errMsg 错误信息
     */
    public static WechatWorkResult error(String errMsg) {
        return error("-1", errMsg);
    }

    /**
     * 构造一个本地错误结果
     *
     * @param errCode 错误码
     * @param errMsg  错误信息
     */
    public static WechatWorkResult error(String errCode, String errMsg) {
        WechatWorkResult result = new WechatWorkResult();
        result.setErrCode(errCode);
        result.setErrMsg(errMsg);
        result.setLocalError(true);
        return result;
    }

    /**
     * 是否成功：依据企业微信协议，errcode 为 0 即视为成功（不校验 errmsg）
     */
    public boolean isSuccess() {
        return "0".equals(errCode);
    }
}
