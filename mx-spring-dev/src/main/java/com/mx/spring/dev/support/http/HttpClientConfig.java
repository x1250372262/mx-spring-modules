package com.mx.spring.dev.support.http;

import com.mx.spring.dev.config.MxConfig;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/6.
 * @Description: RestClient 配置（底层 Apache HttpClient 5，通过 mx.config.http.* 可覆盖）
 */
@Configuration
@EnableConfigurationProperties(MxConfig.class)
public class HttpClientConfig {

    @Bean
    public RestClient restClient(MxConfig mxConfig, RestClient.Builder builder) {
        MxConfig.Http c = mxConfig.getHttp();

        return builder
                .requestFactory(new HttpComponentsClientHttpRequestFactory(
                        HttpClients.custom()
                                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                                        .setMaxConnTotal(c.getPoolMaxTotal())
                                        .setMaxConnPerRoute(c.getPoolMaxPerRoute())
                                        .setDefaultSocketConfig(SocketConfig.custom()
                                                .setSoTimeout(Timeout.ofSeconds(c.getResponseTimeoutSeconds()))
                                                .build())
                                        .setDefaultConnectionConfig(ConnectionConfig.custom()
                                                .setConnectTimeout(Timeout.ofSeconds(c.getConnectTimeoutSeconds()))
                                                .build())
                                        .build())
                                .build()))
                .build();
    }
}
