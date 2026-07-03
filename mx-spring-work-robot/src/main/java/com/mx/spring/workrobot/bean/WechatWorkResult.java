package com.mx.spring.workrobot.bean;

import com.mx.spring.dev.support.json.JSONObject;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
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
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
public class WechatWorkResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String errCode;
    private String errMsg;

    public static WechatWorkResult from(JSONObject jsonObject) {
        return new WechatWorkResult(jsonObject.getStr("errcode"), jsonObject.getStr("errmsg"));
    }

    public boolean isSuccess() {
        return "0".equals(errCode) && "ok".equals(errMsg);
    }
}
