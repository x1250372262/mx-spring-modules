package com.mx.spring.workrobot;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.FileUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.workrobot.message.FileMessage;
import com.mx.spring.workrobot.message.ImageMessage;
import com.mx.spring.workrobot.message.MarkdownMessage;
import com.mx.spring.workrobot.message.MarkdownV2Message;
import com.mx.spring.workrobot.message.NewsMessage;
import com.mx.spring.workrobot.message.TemplateCardMessage;
import com.mx.spring.workrobot.message.TextMessage;
import com.mx.spring.workrobot.message.VoiceMessage;
import com.mx.spring.workrobot.message.IWechatMessage;
import com.mx.spring.workrobot.bean.WechatNewsItem;
import com.mx.spring.workrobot.bean.WechatTemplateCard;
import com.mx.spring.workrobot.bean.WechatWorkResult;
import com.mx.spring.workrobot.code.WorkRobotCode;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: mengxiang.
 * @Date 2026/10/29.
 * @description: 企业微信机器人发送器（Spring 托管），支持多机器人按名称路由。
 * <p>
 * 由 {@link com.mx.spring.workrobot.config.WorkRobotAutoConfiguration} 依据
 * {@code mx.work-robot.*} 配置创建。相比静态工具类 {@link WechatWorkRobot}，本发送器：
 * </p>
 * <ul>
 *   <li>无需每次传入 webhook 地址：通过机器人名称（或默认机器人）定位 webhook；</li>
 *   <li>统一应用配置中的发送/上传超时；</li>
 *   <li>发送前做本地参数校验（长度、大小、条数等，遵循企业微信官方限制）；</li>
 *   <li>内置按机器人维度的滑动窗口限流（官方限制：每个机器人 20 条/分钟）；</li>
 *   <li>直接返回标准 {@link MxResult}：成功→00000，企业微信协议错误码原样透出，本地校验/限流
 *       错误使用 {@link WorkRobotCode}；mediaId 放入 data，type/createdAt 放入 attrs。</li>
 * </ul>
 * 底层 {@link WechatWorkRobot} 仍返回领域结果 {@link WechatWorkResult}，本发送器在其边界完成转换。
 */
public class WorkRobotSender {

    /**
     * 文本内容最大字节数（企业微信官方限制：2048）
     */
    private static final int TEXT_MAX_BYTES = 2048;
    /**
     * markdown / markdown_v2 内容最大字节数（企业微信官方限制：4096）
     */
    private static final int MARKDOWN_MAX_BYTES = 4096;
    /**
     * 图文消息最多条数（企业微信官方限制：8）
     */
    private static final int NEWS_MAX_ITEMS = 8;
    /**
     * 图片大小上限：2MB
     */
    private static final long IMAGE_MAX_SIZE = 2 * 1024 * 1024L;
    /**
     * 普通文件大小上限：20MB
     */
    private static final long FILE_MAX_SIZE = 20 * 1024 * 1024L;
    /**
     * 语音文件大小上限：2MB
     */
    private static final long VOICE_MAX_SIZE = 2 * 1024 * 1024L;
    /**
     * 上传文件最小字节数（企业微信要求大于 5 字节）
     */
    private static final int UPLOAD_MIN_BYTES = 5;

    private final Map<String, String> robotUrls;
    private final String defaultRobot;
    private final int sendTimeout;
    private final int uploadTimeout;
    private final RobotRateLimiter rateLimiter;

    public WorkRobotSender(Map<String, String> robotUrls, String defaultRobot,
                           int sendTimeout, int uploadTimeout, int rateLimitPerMinute) {
        this.robotUrls = robotUrls == null ? Collections.emptyMap() : robotUrls;
        this.defaultRobot = defaultRobot;
        this.sendTimeout = sendTimeout;
        this.uploadTimeout = uploadTimeout;
        this.rateLimiter = new RobotRateLimiter(rateLimitPerMinute);
    }

    /**
     * 已配置的机器人名称集合
     */
    public Set<String> robotNames() {
        return robotUrls.keySet();
    }

    /**
     * 默认机器人名称
     */
    public String defaultRobot() {
        return defaultRobot;
    }

    // ==================== 通用发送 ====================

    /**
     * 使用默认机器人发送消息
     */
    public MxResult send(IWechatMessage message) {
        return send(defaultRobot, message);
    }

    /**
     * 使用指定机器人发送消息
     *
     * @param robot   机器人名称，为空时使用默认机器人
     * @param message 消息体
     */
    public MxResult send(String robot, IWechatMessage message) {
        String url = resolveWebhook(robot);
        if (StringUtils.isBlank(url)) {
            return notConfigured(robot);
        }
        if (!rateLimiter.tryAcquire(url)) {
            return MxResult.create(WorkRobotCode.RATE_LIMIT_EXCEEDED);
        }
        return toMx(WechatWorkRobot.send(url, message, sendTimeout));
    }

    // ==================== 文本消息 ====================

    public MxResult sendText(String content) {
        return sendText(defaultRobot, content);
    }

    public MxResult sendText(String robot, String content) {
        MxResult invalid = checkContent(content, TEXT_MAX_BYTES, "文本");
        if (invalid != null) {
            return invalid;
        }
        return send(robot, TextMessage.of(content));
    }

    /**
     * 发送文本消息 - 支持@功能
     *
     * @param robot               机器人名称，为空时使用默认机器人
     * @param content             文本内容
     * @param mentionedList       userid列表，如 Arrays.asList("wangqing", "@all")，可为null
     * @param mentionedMobileList 手机号列表，如 Arrays.asList("13800001111", "@all")，可为null
     */
    public MxResult sendText(String robot, String content, List<String> mentionedList, List<String> mentionedMobileList) {
        MxResult invalid = checkContent(content, TEXT_MAX_BYTES, "文本");
        if (invalid != null) {
            return invalid;
        }
        return send(robot, TextMessage.of(content, mentionedList, mentionedMobileList));
    }

    // ==================== Markdown 消息 ====================

    public MxResult sendMarkdown(String content) {
        return sendMarkdown(defaultRobot, content);
    }

    public MxResult sendMarkdown(String robot, String content) {
        MxResult invalid = checkContent(content, MARKDOWN_MAX_BYTES, "markdown");
        if (invalid != null) {
            return invalid;
        }
        return send(robot, MarkdownMessage.of(content));
    }

    /**
     * 发送 Markdown V2 消息（默认机器人）- 支持更丰富的Markdown语法
     */
    public MxResult sendMarkdownV2(String content) {
        return sendMarkdownV2(defaultRobot, content);
    }

    /**
     * 发送 Markdown V2 消息 - 支持更丰富的Markdown语法
     * 注意：不支持字体颜色和@群成员语法，客户端4.1.36版本以下显示为纯文本
     */
    public MxResult sendMarkdownV2(String robot, String content) {
        MxResult invalid = checkContent(content, MARKDOWN_MAX_BYTES, "markdown");
        if (invalid != null) {
            return invalid;
        }
        return send(robot, MarkdownV2Message.of(content));
    }

    // ==================== 图片消息 ====================

    /**
     * 使用默认机器人发送图片（自动读取文件转 base64+md5，支持 JPG/PNG，不超过 2MB）
     */
    public MxResult sendImage(File file) {
        return sendImage(defaultRobot, file);
    }

    /**
     * 使用指定机器人发送图片（自动读取文件转 base64+md5，支持 JPG/PNG，不超过 2MB）
     */
    public MxResult sendImage(String robot, File file) {
        MxResult invalid = checkImageFile(file);
        if (invalid != null) {
            return invalid;
        }
        byte[] fileBytes = FileUtil.readBytes(file);
        String base64 = Base64.encode(fileBytes);
        String md5 = DigestUtil.md5Hex(fileBytes);
        return sendImage(robot, base64, md5);
    }

    /**
     * 使用默认机器人发送图片（直接传入 base64 + md5）
     */
    public MxResult sendImage(String base64, String md5) {
        return sendImage(defaultRobot, base64, md5);
    }

    /**
     * 使用指定机器人发送图片（直接传入 base64 + md5）
     */
    public MxResult sendImage(String robot, String base64, String md5) {
        return send(robot, ImageMessage.of(base64, md5));
    }

    // ==================== 图文消息 ====================

    public MxResult sendNews(WechatNewsItem item) {
        return sendNews(defaultRobot, item);
    }

    public MxResult sendNews(String robot, WechatNewsItem item) {
        if (item == null) {
            return MxResult.create(WorkRobotCode.NEWS_EMPTY);
        }
        return send(robot, NewsMessage.of(item));
    }

    public MxResult sendNews(List<WechatNewsItem> items) {
        return sendNews(defaultRobot, items);
    }

    public MxResult sendNews(String robot, List<WechatNewsItem> items) {
        MxResult invalid = checkNews(items);
        if (invalid != null) {
            return invalid;
        }
        return send(robot, NewsMessage.of(items));
    }

    // ==================== 文件 / 语音 / 模板卡片 ====================

    public MxResult sendFile(String mediaId) {
        return sendFile(defaultRobot, mediaId);
    }

    public MxResult sendFile(String robot, String mediaId) {
        if (StringUtils.isBlank(mediaId)) {
            return MxResult.create(WorkRobotCode.MEDIA_ID_EMPTY);
        }
        return send(robot, FileMessage.of(mediaId));
    }

    public MxResult sendVoice(String mediaId) {
        return sendVoice(defaultRobot, mediaId);
    }

    public MxResult sendVoice(String robot, String mediaId) {
        if (StringUtils.isBlank(mediaId)) {
            return MxResult.create(WorkRobotCode.MEDIA_ID_EMPTY);
        }
        return send(robot, VoiceMessage.of(mediaId));
    }

    public MxResult sendTemplateCard(WechatTemplateCard templateCard) {
        return sendTemplateCard(defaultRobot, templateCard);
    }

    public MxResult sendTemplateCard(String robot, WechatTemplateCard templateCard) {
        if (templateCard == null) {
            return MxResult.create(WorkRobotCode.TEMPLATE_CARD_EMPTY);
        }
        return send(robot, TemplateCardMessage.of(templateCard));
    }

    // ==================== 文件上传 ====================

    /**
     * 使用默认机器人上传普通文件获取 media_id
     */
    public MxResult uploadFile(File file) {
        return uploadFile(defaultRobot, file);
    }

    public MxResult uploadFile(String robot, File file) {
        return upload(robot, file, "file");
    }

    public MxResult uploadFile(String robot, String filePath) {
        return upload(robot, new File(filePath), "file");
    }

    /**
     * 使用默认机器人上传语音文件获取 media_id（仅支持 AMR 格式，不超过 2M，播放长度不超过 60s）
     */
    public MxResult uploadVoice(File file) {
        return uploadVoice(defaultRobot, file);
    }

    public MxResult uploadVoice(String robot, File file) {
        return upload(robot, file, "voice");
    }

    public MxResult uploadVoice(String robot, String filePath) {
        return upload(robot, new File(filePath), "voice");
    }

    private MxResult upload(String robot, File file, String type) {
        String url = resolveWebhook(robot);
        if (StringUtils.isBlank(url)) {
            return notConfigured(robot);
        }
        MxResult invalid = checkUploadFile(file, "voice".equals(type));
        if (invalid != null) {
            return invalid;
        }
        return toMx(WechatWorkRobot.uploadMedia(url, file, type, uploadTimeout));
    }

    /**
     * 使用默认机器人上传文件并发送文件消息
     */
    public MxResult uploadAndSendFile(File file) {
        return uploadAndSendFile(defaultRobot, file);
    }

    public MxResult uploadAndSendFile(String robot, File file) {
        MxResult up = upload(robot, file, "file");
        if (!up.isSuccess()) {
            return up;
        }
        return sendFile(robot, up.data());
    }

    public MxResult uploadAndSendFile(String robot, String filePath) {
        return uploadAndSendFile(robot, new File(filePath));
    }

    /**
     * 使用默认机器人上传语音文件并发送语音消息
     */
    public MxResult uploadAndSendVoice(File file) {
        return uploadAndSendVoice(defaultRobot, file);
    }

    public MxResult uploadAndSendVoice(String robot, File file) {
        MxResult up = upload(robot, file, "voice");
        if (!up.isSuccess()) {
            return up;
        }
        return sendVoice(robot, up.data());
    }

    public MxResult uploadAndSendVoice(String robot, String filePath) {
        return uploadAndSendVoice(robot, new File(filePath));
    }

    // ==================== 结果转换 ====================

    /**
     * 将领域结果 {@link WechatWorkResult} 转换为标准 {@link MxResult}：
     * <ul>
     *   <li>errcode=0 视为成功(00000)，mediaId 放入 data，type/created_at 放入 attrs；</li>
     *   <li>本地错误（网络/解析等，由 {@link WechatWorkResult#isLocalError()} 判定）映射为 {@link WorkRobotCode#REQUEST_ERROR}；</li>
     *   <li>企业微信协议返回的非 0 errcode 原样作为 code，errmsg 作为 msg。</li>
     * </ul>
     */
    private MxResult toMx(WechatWorkResult r) {
        if (r == null) {
            return MxResult.create(WorkRobotCode.REQUEST_ERROR);
        }
        if (r.isSuccess()) {
            MxResult m = MxResult.ok();
            if (StringUtils.isNotBlank(r.getMediaId())) {
                m.data(r.getMediaId());
            }
            if (StringUtils.isNotBlank(r.getType())) {
                m.attr("type", r.getType());
            }
            if (StringUtils.isNotBlank(r.getCreatedAt())) {
                m.attr("createdAt", r.getCreatedAt());
            }
            return m;
        }
        if (r.isLocalError()) {
            return MxResult.create(WorkRobotCode.REQUEST_ERROR).msg(r.getErrMsg());
        }
        return MxResult.create(r.getErrCode()).msg(r.getErrMsg());
    }

    // ==================== 本地校验（返回 MxResult，null 表示通过）====================

    private MxResult checkContent(String content, int maxBytes, String label) {
        if (StringUtils.isBlank(content)) {
            return MxResult.create(WorkRobotCode.CONTENT_EMPTY).msg(label + "内容不能为空");
        }
        int bytes = content.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > maxBytes) {
            return MxResult.create(WorkRobotCode.CONTENT_TOO_LONG)
                    .msg(label + "内容不能超过" + maxBytes + "字节，当前" + bytes + "字节");
        }
        return null;
    }

    private MxResult checkNews(List<WechatNewsItem> items) {
        if (items == null || items.isEmpty()) {
            return MxResult.create(WorkRobotCode.NEWS_EMPTY);
        }
        if (items.size() > NEWS_MAX_ITEMS) {
            return MxResult.create(WorkRobotCode.NEWS_TOO_MANY)
                    .msg("图文消息最多" + NEWS_MAX_ITEMS + "条，当前" + items.size() + "条");
        }
        return null;
    }

    private MxResult checkImageFile(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return MxResult.create(WorkRobotCode.IMAGE_EMPTY);
        }
        if (file.length() > IMAGE_MAX_SIZE) {
            return MxResult.create(WorkRobotCode.IMAGE_TOO_LARGE);
        }
        return null;
    }

    private MxResult checkUploadFile(File file, boolean voice) {
        if (file == null || !file.exists() || !file.isFile()) {
            return MxResult.create(WorkRobotCode.FILE_EMPTY);
        }
        long size = file.length();
        if (size <= UPLOAD_MIN_BYTES) {
            return MxResult.create(WorkRobotCode.FILE_TOO_SMALL);
        }
        if (voice) {
            if (size > VOICE_MAX_SIZE) {
                return MxResult.create(WorkRobotCode.VOICE_TOO_LARGE);
            }
            if (!StringUtils.endsWithIgnoreCase(file.getName(), ".amr")) {
                return MxResult.create(WorkRobotCode.VOICE_NOT_AMR);
            }
        } else if (size > FILE_MAX_SIZE) {
            return MxResult.create(WorkRobotCode.FILE_TOO_LARGE);
        }
        return null;
    }

    // ==================== 内部辅助 ====================

    private String resolveWebhook(String robot) {
        String name = StringUtils.isBlank(robot) ? defaultRobot : robot;
        return robotUrls.get(name);
    }

    private MxResult notConfigured(String robot) {
        String name = StringUtils.isBlank(robot) ? defaultRobot : robot;
        return MxResult.create(WorkRobotCode.ROBOT_NOT_CONFIGURED)
                .msg("机器人不存在或未配置 webhook-url: " + name);
    }

    /**
     * 按机器人（webhook）维度的滑动窗口限流器。
     * <p>
     * 企业微信官方限制：每个机器人发送消息不超过 20 条/分钟。limit 小于等于 0 时不限流。
     * </p>
     */
    private static class RobotRateLimiter {

        private static final long WINDOW_MS = 60_000L;

        private final int limit;
        private final Map<String, ArrayDeque<Long>> windows = new ConcurrentHashMap<>();

        RobotRateLimiter(int limit) {
            this.limit = limit;
        }

        /**
         * 尝试为指定 key 获取一个发送配额。
         *
         * @param key 通常为 webhook 地址
         * @return true 表示允许发送
         */
        boolean tryAcquire(String key) {
            if (limit <= 0) {
                return true;
            }
            long now = System.currentTimeMillis();
            ArrayDeque<Long> queue = windows.computeIfAbsent(key, k -> new ArrayDeque<>());
            synchronized (queue) {
                while (!queue.isEmpty() && now - queue.peekFirst() >= WINDOW_MS) {
                    queue.pollFirst();
                }
                if (queue.size() >= limit) {
                    return false;
                }
                queue.addLast(now);
                return true;
            }
        }
    }
}
