package com.mx.spring.mail;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * 邮件模块自动装配，读取 mx.mail.* 配置，创建 MailSender Bean
 *
 * @author mengxiang
 */
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(MailConfig.class)
@ConditionalOnClass(JavaMailSender.class)
@ConditionalOnProperty(prefix = "mx.mail", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MailAutoConfiguration {

    private final MailConfig config;
    private final Environment environment;

    @Bean
    @ConditionalOnMissingBean
    public MailSender mxMailSender(ObjectProvider<JavaMailSender> mailSenderProvider) {
        if (StrUtil.isBlank(config.getFrom())) {
            config.setFrom(environment.getProperty("spring.mail.username", ""));
        }
        return new MailSender(mailSenderProvider, config);
    }
}
