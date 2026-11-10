package com.mx.spring.workrobot.config;

import com.mx.spring.workrobot.WorkRobotSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/10/29.
 * @description: 企业微信机器人自动装配，读取 mx.work-robot.* 配置，创建 WorkRobotSender Bean
 */
@Slf4j
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(WorkRobotProperties.class)
@ConditionalOnProperty(prefix = "mx.work-robot", name = "enabled", havingValue = "true", matchIfMissing = true)
public class WorkRobotAutoConfiguration {

    private final WorkRobotProperties properties;

    @Bean
    @ConditionalOnMissingBean
    public WorkRobotSender workRobotSender() {
        Map<String, String> robotUrls = new HashMap<>();
        Map<String, WorkRobotProperties.RobotConfig> robots = properties.getRobots();
        if (robots != null) {
            for (Map.Entry<String, WorkRobotProperties.RobotConfig> entry : robots.entrySet()) {
                String webhookUrl = entry.getValue().getWebhookUrl();
                if (StringUtils.isBlank(webhookUrl)) {
                    log.warn("机器人 [{}] 未配置 webhook-url，已忽略", entry.getKey());
                    continue;
                }
                robotUrls.put(entry.getKey(), webhookUrl);
            }
        }
        if (robotUrls.isEmpty()) {
            log.warn("未配置任何企业微信机器人（mx.work-robot.robots），发送时将返回错误结果");
        } else {
            log.info("企业微信机器人初始化完成, 共 {} 个: {}", robotUrls.size(), robotUrls.keySet());
        }
        return new WorkRobotSender(robotUrls, properties.getDefaultRobot(),
                properties.getSendTimeout(), properties.getUploadTimeout(), properties.getRateLimitPerMinute());
    }
}
