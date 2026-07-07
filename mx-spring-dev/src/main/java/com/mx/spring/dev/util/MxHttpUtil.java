package com.mx.spring.dev.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.dev.support.json.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

import static com.mx.spring.dev.code.Code.SERVER_REQUEST_ERROR;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public class MxHttpUtil {


    private static MxResult create(String result) {
        if (StringUtils.isBlank(result)) {
            return MxResult.create(SERVER_REQUEST_ERROR);
        }
        Map<String, Object> resultMap = JSON.parseObject(result, new TypeReference<>() {
        });
        if (CollUtil.isEmpty(resultMap)) {
            return MxResult.create(SERVER_REQUEST_ERROR);
        }
        MxResult mxResult = MxResult.create();
        Object code = resultMap.remove("code");
        if (code != null) {
            mxResult.code(Convert.toStr(code));
        }
        Object msg = resultMap.remove("msg");
        if (msg != null) {
            mxResult.msg(Convert.toStr(msg));
        }
        mxResult.attrs(resultMap);
        return mxResult;
    }

    public static MxResult get(String url, Map<String, Object> params, int timeout) {
        return create(HttpUtil.get(url, params, timeout));
    }

    public static MxResult get(String url, Map<String, Object> params) {
        return create(HttpUtil.get(url, params));
    }

    public static MxResult post(String url, Map<String, Object> params, int timeout) {
        return create(HttpUtil.post(url, params, timeout));
    }

    public static MxResult post(String url, Map<String, Object> params) {
        return create(HttpUtil.post(url, params));
    }

    public static void main(String[] args) {
        Map<String,Object> param = new HashMap<>();
        param.put("productName","手机");
       MxResult result =  get("http://localhost:8080/mx/demo/product/list", param);
        System.out.println(result.toJson());
    }
}
