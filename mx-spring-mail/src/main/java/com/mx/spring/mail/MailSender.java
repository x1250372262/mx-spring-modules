package com.mx.spring.mail;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.mail.bean.MailAttachment;
import com.mx.spring.mail.bean.MailSendBean;
import com.mx.spring.mail.code.MailCode;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 邮件发送器：由 MailAutoConfiguration 创建，读取 mx.mail.* 配置，统一返回 {@link MxResult}。
 *
 * <p>成功返回 {@code MxResult.ok()}；参数校验、服务不可用、底层异常分别返回 {@link MailCode} 对应错误码，
 * 失败只记日志不抛异常。JavaMailSender 通过 ObjectProvider 延迟获取，未配置 spring.mail.host 时不影响启动。</p>
 *
 * @author mengxiang
 */
@Slf4j
@RequiredArgsConstructor
public class MailSender {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final MailConfig config;

    /**
     * 发送纯文本邮件
     */
    public MxResult send(String to, String subject, String content) {
        return send(MailSendBean.of(to, subject, content));
    }

    /**
     * 发送 HTML 邮件
     */
    public MxResult sendHtml(String to, String subject, String html) {
        return send(MailSendBean.builder().to(to).subject(subject).content(html).html(true).build());
    }

    /**
     * 发送纯文本邮件并携带附件
     */
    public MxResult send(String to, String subject, String content, MailAttachment... attachments) {
        MailSendBean bean = MailSendBean.of(to, subject, content);
        if (attachments != null && attachments.length > 0) {
            bean.getAttachments().addAll(Arrays.asList(attachments));
        }
        return send(bean);
    }

    /**
     * 全参数发送，返回标准 MxResult
     */
    public MxResult send(MailSendBean bean) {
        if (bean == null) {
            log.warn("邮件参数为空，跳过发送");
            return MxResult.create(MailCode.PARAM_EMPTY);
        }
        String subject = StrUtil.nullToEmpty(bean.getSubject());
        String[] to = splitAddress(bean.getTo());
        if (to.length == 0) {
            log.warn("邮件 [{}] 未指定收件人，跳过发送", subject);
            return MxResult.create(MailCode.NO_RECIPIENT);
        }
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            log.error("未配置 spring.mail.host，JavaMailSender 不可用，邮件 [{}] 未发送", subject);
            return MxResult.create(MailCode.SENDER_UNAVAILABLE);
        }
        String from = StrUtil.blankToDefault(bean.getFrom(),
                StrUtil.blankToDefault(config.getFrom(), ""));
        if (StrUtil.isBlank(from)) {
            log.error("未配置发件人（mx.mail.from 或 spring.mail.username），邮件 [{}] 未发送", subject);
            return MxResult.create(MailCode.FROM_EMPTY);
        }

        long start = System.currentTimeMillis();
        List<MailAttachment> attachments = bean.getAttachments();
        int attachmentCount = attachments == null ? 0 : attachments.size();
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from, StrUtil.blankToDefault(bean.getPersonal(), config.getPersonal()));
            helper.setTo(to);
            setIfPresent(helper, bean.getCc(), true);
            setIfPresent(helper, bean.getBcc(), false);
            if (StrUtil.isNotBlank(bean.getReplyTo())) {
                helper.setReplyTo(bean.getReplyTo());
            }
            helper.setSubject(subject);
            helper.setText(StrUtil.nullToEmpty(bean.getContent()), bean.isHtml());

            if (attachments != null) {
                for (MailAttachment attachment : attachments) {
                    addAttachment(helper, attachment);
                }
            }

            mailSender.send(message);
            log.info("邮件发送成功，主题：{}，收件人：{}，附件数：{}，耗时：{}ms", subject, bean.getTo(),
                    attachmentCount, System.currentTimeMillis() - start);
            return MxResult.ok();
        } catch (Exception e) {
            log.error("邮件发送失败，主题：{}，收件人：{}", subject, bean.getTo(), e);
            return MxResult.create(MailCode.SEND_ERROR)
                    .msg(StrUtil.nullToDefault(e.getMessage(), MailCode.SEND_ERROR.msg()));
        } finally {
            releaseAttachments(attachments);
        }
    }

    private void setIfPresent(MimeMessageHelper helper, String addresses, boolean cc) throws MessagingException {
        String[] array = splitAddress(addresses);
        if (array.length == 0) {
            return;
        }
        if (cc) {
            helper.setCc(array);
        } else {
            helper.setBcc(array);
        }
    }

    private void addAttachment(MimeMessageHelper helper, MailAttachment attachment)
            throws MessagingException, FileNotFoundException {
        if (attachment == null) {
            return;
        }
        String fileName = StrUtil.blankToDefault(attachment.getFileName(), "attachment");
        if (attachment.getBytes() != null) {
            helper.addAttachment(fileName, new ByteArrayResource(attachment.getBytes()));
        } else if (attachment.getSource() instanceof FileSystemResource fileResource && !fileResource.exists()) {
            throw new FileNotFoundException("附件不存在：" + fileResource.getPath());
        } else if (attachment.getSource() != null) {
            helper.addAttachment(fileName, attachment.getSource());
        }
    }

    private void releaseAttachments(List<MailAttachment> attachments) {
        if (attachments == null) {
            return;
        }
        try {
            attachments.clear();
        } catch (UnsupportedOperationException e) {
            log.debug("附件列表不可变，跳过清空");
        }
    }

    private String[] splitAddress(String addresses) {
        if (StrUtil.isBlank(addresses)) {
            return new String[0];
        }
        return StrUtil.split(addresses.replace('，', ','), ',').stream()
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .toArray(String[]::new);
    }
}
