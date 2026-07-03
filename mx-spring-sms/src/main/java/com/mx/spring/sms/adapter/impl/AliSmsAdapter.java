package com.mx.spring.sms.adapter.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendBatchSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendBatchSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.sms.adapter.ISmsAdapter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

import static com.mx.spring.sms.code.SmsCode.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 阿里云短信适配器
 */
@Slf4j
public class AliSmsAdapter implements ISmsAdapter {

    private String aliSign;
    private Client client;
    private Map<String, String> templateIdMap;

    public AliSmsAdapter() {
    }

    public AliSmsAdapter(String secretId, String secretKey, String aliSign, String aliTemplateCode, String aliEndpoint) {
        if (StringUtils.isBlank(secretId) || StringUtils.isBlank(secretKey)
                || StringUtils.isBlank(aliSign) || StringUtils.isBlank(aliTemplateCode) || StringUtils.isBlank(aliEndpoint)) {
            throw new RuntimeException(I18nHelper.getMsg(CHANNEL_ERROR.i18nKey(), CHANNEL_ERROR.msg()));
        }
        String[] templateIds = StringUtils.split(aliTemplateCode, "|");
        if (templateIds == null || templateIds.length == 0) {
            throw new RuntimeException(I18nHelper.getMsg(CHANNEL_ERROR.i18nKey(), CHANNEL_ERROR.msg()));
        }
        this.aliSign = aliSign;
        templateIdMap = new HashMap<>();
        for (String templateId : templateIds) {
            String[] arr = StringUtils.split(templateId, "=");
            if (arr == null || arr.length == 0) {
                continue;
            }
            if (arr.length == 2) {
                templateIdMap.put(arr[0], arr[1]);
            } else {
                templateIdMap.put(MX_TEMPLATE_ID, templateId);
            }
        }
        Config config = new Config().setAccessKeyId(secretId).setAccessKeySecret(secretKey).setEndpoint(aliEndpoint);
        try {
            client = new Client(config);
        } catch (Exception e) {
            log.error("阿里云短信初始化失败", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public MxResult send(String mobile, String templateKey, Object params) throws Exception {
        if (params == null || StringUtils.isBlank(mobile)) {
            return MxResult.create(PARAMS_NOT_EMPTY);
        }
        return send(ListUtil.toList(mobile), templateKey, params);
    }

    @Override
    public MxResult send(List<String> mobileList, String templateKey, Object params) throws Exception {
        if (params == null || CollUtil.isEmpty(mobileList)) {
            return MxResult.create(PARAMS_NOT_EMPTY);
        }
        if (StringUtils.isBlank(templateKey)) {
            templateKey = MX_TEMPLATE_ID;
        }
        String templateId = templateIdMap.get(templateKey);
        if (StringUtils.isBlank(templateId)) {
            return MxResult.create(TEMPLATE_ID_ERROR);
        }

        List<String> signList = new ArrayList<>(Collections.nCopies(mobileList.size(), aliSign));
        List<String> templateParamList = new ArrayList<>(Collections.nCopies(mobileList.size(),
                params instanceof String ? (String) params : JSON.toJSONString(params)));
        SendBatchSmsRequest sendReq = new SendBatchSmsRequest()
                .setPhoneNumberJson(JSON.toJSONString(mobileList))
                .setSignNameJson(JSON.toJSONString(signList))
                .setTemplateCode(templateId)
                .setTemplateParamJson(JSON.toJSONString(templateParamList));
        SendBatchSmsResponse sendResp = client.sendBatchSms(sendReq);
        String code = sendResp.body.code;
        if (StringUtils.isBlank(code)) {
            return MxResult.create(SEND_ERROR);
        }
        if (Objects.equals(code.toUpperCase(), RESULT_SUCCESS)) {
            return MxResult.ok();
        }
        return MxResult.create(SEND_ERROR);
    }

    @Override
    public MxResult send(String mobile, Object params) throws Exception {
        return send(mobile, null, params);
    }

    @Override
    public MxResult send(List<String> mobileList, Object params) throws Exception {
        return send(mobileList, null, params);
    }
}
