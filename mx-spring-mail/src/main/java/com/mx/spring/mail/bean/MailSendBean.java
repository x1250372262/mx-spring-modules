package com.mx.spring.mail.bean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 邮件发送参数：收件人必填，发件人/昵称不填时取 mx.mail.from / mx.mail.personal（再回退 spring.mail.username）
 *
 * @author mengxiang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MailSendBean {

    /**
     * 收件人，多个用英文或中文逗号分隔
     */
    private String to;

    /**
     * 抄送，多个用逗号分隔
     */
    private String cc;

    /**
     * 密送，多个用逗号分隔
     */
    private String bcc;

    /**
     * 邮件主题
     */
    private String subject;

    /**
     * 邮件正文
     */
    private String content;

    /**
     * 正文是否为 HTML
     */
    private boolean html;

    /**
     * 发件人，为空取 mx.mail.from / spring.mail.username
     */
    private String from;

    /**
     * 发件人昵称，为空取 mx.mail.personal
     */
    private String personal;

    /**
     * 回复地址，为空不设置
     */
    private String replyTo;

    /**
     * 附件列表，附件定义见 {@link MailAttachment}
     */
    @Builder.Default
    private List<MailAttachment> attachments = new ArrayList<>();

    public static MailSendBean of(String to, String subject, String content) {
        return builder().to(to).subject(subject).content(content).build();
    }
}
