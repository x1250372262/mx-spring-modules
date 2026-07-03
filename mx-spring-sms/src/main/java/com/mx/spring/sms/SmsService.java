package com.mx.spring.sms;

import com.mx.spring.dev.result.MxResult;
import com.mx.spring.sms.adapter.ISmsAdapter;
import com.mx.spring.sms.code.SmsCode;

import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 短信服务，从 SmsAutoConfiguration 注入 adapterMap
 */
public class SmsService {

    private final Map<String, ISmsAdapter> adapterMap;
    private final String defaultChannel;

    public SmsService(Map<String, ISmsAdapter> adapterMap, String defaultChannel) {
        this.adapterMap = adapterMap;
        this.defaultChannel = defaultChannel;
    }

    public MxResult sendByChannel(String channel, String mobile, Object params) {
        ISmsAdapter adapter = adapterMap.get(channel);
        if (adapter == null) {
            return MxResult.create(SmsCode.CHANNEL_ERROR);
        }
        try {
            return adapter.send(mobile, params);
        } catch (Exception e) {
            return MxResult.create(SmsCode.SEND_ERROR);
        }
    }

    public MxResult sendByChannel(String channel, List<String> mobileList, Object params) {
        ISmsAdapter adapter = adapterMap.get(channel);
        if (adapter == null) {
            return MxResult.create(SmsCode.CHANNEL_ERROR);
        }
        try {
            return adapter.send(mobileList, params);
        } catch (Exception e) {
            return MxResult.create(SmsCode.SEND_ERROR);
        }
    }

    public MxResult sendByChannel(String channel, String mobile, String templateKey, Object params) {
        ISmsAdapter adapter = adapterMap.get(channel);
        if (adapter == null) {
            return MxResult.create(SmsCode.CHANNEL_ERROR);
        }
        try {
            return adapter.send(mobile, templateKey, params);
        } catch (Exception e) {
            return MxResult.create(SmsCode.SEND_ERROR);
        }
    }

    public MxResult sendByChannel(String channel, List<String> mobileList, String templateKey, Object params) {
        ISmsAdapter adapter = adapterMap.get(channel);
        if (adapter == null) {
            return MxResult.create(SmsCode.CHANNEL_ERROR);
        }
        try {
            return adapter.send(mobileList, templateKey, params);
        } catch (Exception e) {
            return MxResult.create(SmsCode.SEND_ERROR);
        }
    }

    public MxResult send(String mobile, Object params) {
        return sendByChannel(defaultChannel, mobile, params);
    }

    public MxResult send(List<String> mobileList, Object params) {
        return sendByChannel(defaultChannel, mobileList, params);
    }

    public MxResult send(String mobile, String templateKey, Object params) {
        return sendByChannel(defaultChannel, mobile, templateKey, params);
    }

    public MxResult send(List<String> mobileList, String templateKey, Object params) {
        return sendByChannel(defaultChannel, mobileList, templateKey, params);
    }
}
