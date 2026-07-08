package com.mx.spring.security.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mx.security")
@Data
public class MxSecurityConfig {

    /**
     * 项目名称，默认 default
     */
    private String project = "default";

    /**
     * 客户端名称，默认 default
     */
    private String client = "default";

    /**
     * 设备类型，默认 pc
     */
    private String device = "pc";

    /**
     * 验证错误N次后锁定账户，0=不锁定
     */
    private Integer errorCount = 0;

    /**
     * 是否开启日志记录，默认 false
     */
    private boolean openLog = false;

    /**
     * 登录拦截排除的路径，用|分割
     */
    private String excludePathPatterns;

    /**
     * 是否检查挂机锁定，默认 false
     */
    private boolean checkLock = false;

    /**
     * 是否检查需修改默认密码，默认 false
     */
    private boolean checkDefaultPassword = false;

    /**
     * 缓存类型 local / redis，默认 local
     */
    private String cacheStore = "local";

    /**
     * 扫码登录配置
     */
    private ScanLogin scanLogin = new ScanLogin();

    @Data
    public static class ScanLogin {
        /**
         * 二维码有效期 单位秒，默认 180
         */
        private Integer qrCodeExpire = 180;
        /**
         * 缓存存储类型 local / redis，默认 local
         */
        private String cacheStore = "local";
        /**
         * 是否开启每天0点清理过期二维码，默认 false
         */
        private boolean openClearExpire = false;
    }
}
