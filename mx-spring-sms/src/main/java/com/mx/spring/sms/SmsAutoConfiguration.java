package com.mx.spring.sms;

import com.mx.spring.sms.adapter.ISmsAdapter;
import com.mx.spring.sms.adapter.impl.AliSmsAdapter;
import com.mx.spring.sms.adapter.impl.ChineseSmsAdapter;
import com.mx.spring.sms.adapter.impl.TxSmsAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 短信模块自动装配，读取 sms.* 配置，创建 SmsService Bean
 */
@Slf4j
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(SmsConfig.class)
public class SmsAutoConfiguration {

    private final SmsConfig properties;

    @Bean
    public SmsService smsService() {
        Map<String, ISmsAdapter> adapterMap = new HashMap<>();
        Map<String, SmsConfig.ChannelConfig> channels = properties.getChannels();
        if (channels == null || channels.isEmpty()) {
            log.warn("未配置任何短信通道");
            return new SmsService(adapterMap, properties.getDefaultChannel());
        }
        for (Map.Entry<String, SmsConfig.ChannelConfig> entry : channels.entrySet()) {
            String name = entry.getKey();
            SmsConfig.ChannelConfig cfg = entry.getValue();
            try {
                ISmsAdapter adapter = createAdapter(cfg);
                if (adapter != null) {
                    adapterMap.put(name, adapter);
                    log.info("短信通道 [{}] 初始化成功, type={}", name, cfg.getType());
                }
            } catch (Exception e) {
                log.error("短信通道 [{}] 初始化失败", name, e);
            }
        }
        return new SmsService(adapterMap, properties.getDefaultChannel());
    }

    private ISmsAdapter createAdapter(SmsConfig.ChannelConfig cfg) {
        if (StringUtils.isBlank(cfg.getType())) {
            log.error("短信通道 type 不能为空");
            return null;
        }
        return switch (cfg.getType()) {
            case "smschinese" -> new ChineseSmsAdapter(cfg.getSecretId(), cfg.getSecretKey());
            case "tx" -> new TxSmsAdapter(cfg.getSecretId(), cfg.getSecretKey(),
                    cfg.getTxAppId(), cfg.getTxRegion(), cfg.getTxSignName(), cfg.getTxTemplateCode());
            case "ali" -> new AliSmsAdapter(cfg.getSecretId(), cfg.getSecretKey(),
                    cfg.getAliSign(), cfg.getAliTemplateCode(), cfg.getAliEndpoint());
            default -> {
                try {
                    Class<?> clz = Class.forName(cfg.getType());
                    yield (ISmsAdapter) clz.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    log.error("自定义 SMS Adapter 实例化失败: {}", cfg.getType(), e);
                    yield null;
                }
            }
        };
    }
}
