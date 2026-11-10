package com.mx.spring.workrobot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/10/29.
 * @description: 企业微信机器人配置，对应 application.yml 中的 mx.work-robot.*
 * <p>
 * 支持配置多个机器人，通过 robots 的 key（机器人名称）区分，
 * 调用时不指定名称则使用 defaultRobot 指定的默认机器人。
 * </p>
 */
@Data
@ConfigurationProperties(prefix = "mx.work-robot")
public class WorkRobotProperties {

    /**
     * 是否启用机器人模块，默认 true
     */
    private boolean enabled = true;

    /**
     * 默认机器人名称，调用不带机器人名称时使用该机器人，默认 default
     */
    private String defaultRobot = "default";

    /**
     * 发送消息超时时间（毫秒），小于等于 0 表示不设置超时，默认 5000
     */
    private int sendTimeout = 5000;

    /**
     * 上传文件超时时间（毫秒），小于等于 0 表示不设置超时，默认 30000
     */
    private int uploadTimeout = 30000;

    /**
     * 每个机器人每分钟最大发送条数（企业微信官方限制：20 条/分钟），
     * 小于等于 0 表示不限制，默认 20
     */
    private int rateLimitPerMinute = 20;

    /**
     * 机器人配置，key = 机器人名称
     */
    private Map<String, RobotConfig> robots = new HashMap<>();

    @Data
    public static class RobotConfig {

        /**
         * webhook 地址，格式如：<a href="https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=xxx">...</a>
         */
        private String webhookUrl;

    }

}
