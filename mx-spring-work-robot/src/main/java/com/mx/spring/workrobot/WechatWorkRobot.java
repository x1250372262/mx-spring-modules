package com.mx.spring.workrobot;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.dev.support.json.JSONObject;
import com.mx.spring.workrobot.bean.WechatWorkResult;
import com.mx.spring.workrobot.bean.WechatWorkRobotMessage;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 企业微信机器人消息发送工具类
 */
public class WechatWorkRobot {

    private WechatWorkRobot() {
    }

    public static WechatWorkResult send(String url, WechatWorkRobotMessage message) {
        Map<String, String> headers = new HashMap<>(2);
        headers.put("Content-Type", "application/json");
        headers.put("charset", "utf-8");
        try (HttpResponse httpResponse = HttpUtil.createPost(url)
                .addHeaders(headers)
                .body(JSON.toJSONString(message))
                .execute()) {
            String responseStr = httpResponse.body();
            if (StringUtils.isBlank(responseStr)) {
                return null;
            }
            JSONObject jsonObject = JSON.parseObject(responseStr);
            if (jsonObject == null) {
                return null;
            }
            return WechatWorkResult.from(jsonObject);
        }
    }
}
