package com.mx.spring.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 短信模块配置，对应 application.yml 中的 sms.*
 */
@Data
@ConfigurationProperties(prefix = "mx.sms")
public class SmsConfig {

    /**
     * 默认通道名
     */
    private String defaultChannel = "default";

    /**
     * 通道配置，key = 通道名
     */
    private Map<String, ChannelConfig> channels = new HashMap<>();

    @Data
    public static class ChannelConfig {
        /**
         * 短信服务商：ali / tx / smschinese，或自定义 ISmsAdapter 全类名
         */
        private String type;
        private String secretId;
        private String secretKey;
        /**
         * 腾讯云
         */
        private String txAppId;
        private String txRegion;
        private String txSignName;
        private String txTemplateCode;
        /**
         * 阿里云
         */
        private String aliSign;
        private String aliTemplateCode;
        private String aliEndpoint;
    }
}
