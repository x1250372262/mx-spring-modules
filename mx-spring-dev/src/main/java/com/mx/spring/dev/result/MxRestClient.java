package com.mx.spring.dev.result;

import com.mx.spring.dev.support.http.RestClientWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/6.
 * @Description: 面向公司内部服务的 HTTP 客户端，自动提取 MxResult.data
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MxRestClient {

    private final RestClientWrapper restClientWrapper;


    public MxResult get(String url) {
        return restClientWrapper.get(url, null, null, MxResult.class);
    }

    public MxResult get(String url, Map<String, Object> params) {
        return restClientWrapper.get(url, null, params, MxResult.class);
    }

    public MxResult get(String url, Map<String, String> headers, Map<String, Object> params) {
        return restClientWrapper.get(url, headers, params, MxResult.class);
    }

    public MxResult post(String url) {
        return restClientWrapper.post(url, null, null, MxResult.class);
    }

    public MxResult post(String url, Map<String, Object> params) {
        return restClientWrapper.post(url, null, params, MxResult.class);
    }

    public MxResult post(String url, Map<String, String> headers, Map<String, Object> params) {
        return restClientWrapper.post(url, headers, params, MxResult.class);
    }

    public MxResult postJson(String url) {
        return restClientWrapper.postJson(url, null, null, MxResult.class);
    }

    public MxResult postJson(String url, Map<String, Object> params) {
        return restClientWrapper.postJson(url, null, params, MxResult.class);
    }

    public MxResult postJson(String url, Map<String, String> headers, Map<String, Object> params) {
        return restClientWrapper.postJson(url, headers, params, MxResult.class);
    }

}
