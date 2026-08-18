package com.mx.spring.dev.support.http;

import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * @author mengxiang
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RestClientWrapper {

    private final RestClient restClient;

    public String get(String url) {
        return get(url, null, null, String.class);
    }

    public String get(String url, Map<String, Object> params) {
        return get(url, null, params, String.class);
    }

    public String get(String url, Map<String, String> headers, Map<String, Object> params) {
        return get(url, headers, params, String.class);
    }

    public <T> T get(String url, Map<String, String> headers, Map<String, Object> params, Class<T> responseType) {
        try {
            String fullUri = buildUrl(url, params);
            return restClient.get()
                    .uri(fullUri)
                    .headers(h -> applyHeaders(h, headers))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (req, resp) -> onError("GET", fullUri, resp.getStatusCode().value()))
                    .body(responseType);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException("GET " + url + " request failed", e);
        }
    }

    public String post(String url) {
        return post(url, null, null, String.class);
    }

    public String post(String url, Map<String, Object> params) {
        return post(url, null, params, String.class);
    }

    public String post(String url, Map<String, String> headers, Map<String, Object> params) {
        return post(url, headers, params, String.class);
    }

    public String postJson(String url) {
        return postJson(url, null, null, String.class);
    }

    public String postJson(String url, Map<String, Object> params) {
        return postJson(url, null, params, String.class);
    }

    public String postJson(String url, Map<String, String> headers, Map<String, Object> params) {
        return postJson(url, headers, params, String.class);
    }

    // ================= 内部方法 =================

    /**
     * POST 表单请求（application/x-www-form-urlencoded）
     * 适用于服务端用 String/Integer 等简单类型接收参数的场景
     */
    public <T> T post(String url, Map<String, String> headers, Map<String, Object> params, Class<T> responseType) {
        try {
            return restClient.post()
                    .uri(url)
                    .headers(h -> applyHeaders(h, headers))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(toMultiValueMap(params))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (req, resp) -> onError("POST", url, resp.getStatusCode().value()))
                    .body(responseType);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException("POST " + url + " request failed", e);
        }
    }

    /**
     * POST JSON 请求（application/json）
     * 适用于服务端用 @RequestBody 接收参数的场景
     */
    public <T> T postJson(String url, Map<String, String> headers, Map<String, Object> params, Class<T> responseType) {
        try {
            RestClient.RequestBodySpec spec = restClient.post()
                    .uri(url)
                    .headers(h -> applyHeaders(h, headers));
            if (CollUtil.isNotEmpty(params)) {
                spec.body(params);
            }
            return spec.retrieve()
                    .onStatus(HttpStatusCode::isError,
                            (req, resp) -> onError("POST", url, resp.getStatusCode().value()))
                    .body(responseType);
        } catch (HttpException e) {
            throw e;
        } catch (Exception e) {
            throw new HttpException("POST " + url + " request failed", e);
        }
    }

    private void applyHeaders(org.springframework.http.HttpHeaders h, Map<String, String> headers) {
        if (headers != null && !headers.isEmpty()) {
            headers.forEach(h::add);
        }
    }

    private String buildUrl(String url, Map<String, Object> params) {
        if (CollUtil.isEmpty(params)) {
            return url;
        }
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        params.forEach(builder::queryParam);
        return builder.build().toUriString();
    }

    private MultiValueMap<String, String> toMultiValueMap(Map<String, Object> params) {
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        if (CollUtil.isNotEmpty(params)) {
            params.forEach((k, v) -> {
                if (v != null) {
                    map.add(k, v.toString());
                }
            });
        }
        return map;
    }

    private void onError(String method, String uri, int status) {
        throw new HttpException(String.format("%s %s -> %d", method, uri, status));
    }
}
