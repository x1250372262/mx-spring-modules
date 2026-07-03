package com.mx.spring.sms.adapter;

import com.mx.spring.dev.result.MxResult;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 短信适配器接口
 */
public interface ISmsAdapter {

    String RESULT_SUCCESS = "OK";
    String MX_TEMPLATE_ID = "mxTemplateId";

    MxResult send(String mobile, String templateKey, Object params) throws Exception;

    MxResult send(List<String> mobileList, String templateKey, Object params) throws Exception;

    MxResult send(String mobile, Object params) throws Exception;

    MxResult send(List<String> mobileList, Object params) throws Exception;
}
