package com.mx.spring.mail;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 邮件模块配置，对应 application.yml 中的 mx.mail.*
 *
 * <p>SMTP 连接参数（host/port/username/password/properties）沿用 Spring Boot 标准的 spring.mail.*，
 * 由 Spring 的 MailSenderAutoConfiguration 创建 JavaMailSender；本配置只定义模块自身的发送行为。</p>
 *
 * @author mengxiang
 */
@Data
@ConfigurationProperties(prefix = "mx.mail")
public class MailConfig {

    /**
     * 是否启用邮件模块，默认 true
     */
    private boolean enabled = true;

    /**
     * 默认发件人昵称，为空时使用 from
     */
    private String personal = "系统通知";

    /**
     * 默认发件人地址，为空时回退到 spring.mail.username
     */
    private String from;
}
