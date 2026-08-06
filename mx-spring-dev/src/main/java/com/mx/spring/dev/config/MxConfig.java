package com.mx.spring.dev.config;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 系统配置
 */
@ConfigurationProperties(prefix = "mx.config")
@Data
@NoArgsConstructor
public class MxConfig {

    /**
     * 是否格式化请求，默认 false
     */
    private boolean formatRequest = false;

    /**
     * @MxRequestMapping 扫描的基础包，默认 com.mx
     */
    private String[] basePackages = {"com.mx"};

    /**
     * 国际化配置
     */
    private I18n i18n = new I18n();

    /**
     * HTTP 客户端配置
     */
    private Http http = new Http();

    /**
     * 二维码配置
     */
    private Qrcode qrcode = new Qrcode();

    @Data
    public static class Http {
        /** 连接超时（秒），默认 3 */
        private int connectTimeoutSeconds = 3;
        /** 响应超时（秒），默认 30 */
        private int responseTimeoutSeconds = 30;
        /** 连接池最大连接数，默认 200 */
        private int poolMaxTotal = 200;
        /** 每路由最大连接数，默认 50 */
        private int poolMaxPerRoute = 50;
    }

    @Data
    public static class Qrcode {
        /**
         * 二维码文件保存路径，必填
         */
        private String filePath;

        /**
         * 二维码访问 URL 前缀，空则使用相对地址
         */
        private String webUrl;
    }

    @Data
    public static class I18n {
        /**
         * 是否启用国际化，默认 false
         */
        private boolean enabled = false;

        /**
         * 是否开启回退到默认语言（当前语言无翻译时），默认 true
         */
        private boolean openFallback = true;

        /**
         * 默认语言，默认 zh
         */
        private String defaultLanguage = "zh";

        /**
         * 获取语言的请求头名称，默认 Accept-Language
         */
        private String headerLanguage = "Accept-Language";

        /**
         * IWebmvcI18nConfig 实现类的全限定名
         */
        private String configClass;
    }

}
