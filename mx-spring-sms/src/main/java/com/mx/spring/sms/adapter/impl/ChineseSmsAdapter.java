package com.mx.spring.sms.adapter.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.http.HttpUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.sms.adapter.ISmsAdapter;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mx.spring.sms.code.SmsCode.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 中国网建短信适配器
 */
public class ChineseSmsAdapter implements ISmsAdapter {

    private static final String URL = "https://utf8api.smschinese.cn/";

    private final Map<String, Object> defaultParam;

    public ChineseSmsAdapter() {
        this.defaultParam = new HashMap<>();
    }

    public ChineseSmsAdapter(String secretId, String secretKey) {
        if (StringUtils.isBlank(secretId) || StringUtils.isBlank(secretKey)) {
            throw new RuntimeException(I18nHelper.getMsg(CHANNEL_ERROR.i18nKey(), CHANNEL_ERROR.msg()));
        }
        this.defaultParam = new HashMap<>();
        this.defaultParam.put("Uid", secretId);
        this.defaultParam.put("Key", secretKey);
    }

    @Override
    public MxResult send(String mobile, String templateKey, Object params) throws Exception {
        return send(mobile, params);
    }

    @Override
    public MxResult send(List<String> mobileList, String templateKey, Object params) throws Exception {
        return send(mobileList, params);
    }

    @Override
    public MxResult send(String mobile, Object params) throws Exception {
        if (params == null || StringUtils.isBlank(mobile)) {
            return MxResult.create(PARAMS_NOT_EMPTY);
        }
        return send(ListUtil.toList(mobile), params);
    }

    @Override
    public MxResult send(List<String> mobileList, Object params) throws Exception {
        if (params == null || CollUtil.isEmpty(mobileList)) {
            return MxResult.create(PARAMS_NOT_EMPTY);
        }
        Map<String, Object> paramMap = new HashMap<>(defaultParam);
        paramMap.put("smsMob", String.join(",", mobileList));
        paramMap.put("smsText", params);
        String resultStr = HttpUtil.post(URL, paramMap);
        int result = Integer.parseInt(resultStr);
        if (result >= 1) {
            return MxResult.ok();
        }
        return MxResult.create(SEND_ERROR);
    }
}
