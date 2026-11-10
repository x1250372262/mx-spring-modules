package com.mx.spring.workrobot;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.FileUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.dev.support.json.JSONObject;
import com.mx.spring.workrobot.bean.*;
import com.mx.spring.workrobot.message.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 企业微信机器人消息发送工具类
 */
@Slf4j
public class WechatWorkRobot {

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
    /**
     * 文件上传接口基础地址
     */
    private static final String UPLOAD_BASE_URL = "https://qyapi.weixin.qq.com/cgi-bin/webhook/upload_media";

    private WechatWorkRobot() {
    }

    /**
     * 发送消息
     */
    public static WechatWorkResult send(String url, IWechatMessage message) {
        return send(url, message, 0);
    }

    /**
     * 发送消息（带超时）
     *
     * @param url     webhook地址
     * @param message 消息体
     * @param timeout 超时时间（毫秒），小于等于 0 表示不设置超时
     */
    public static WechatWorkResult send(String url, IWechatMessage message, int timeout) {
        Map<String, String> headers = new HashMap<>(2);
        headers.put("Content-Type", "application/json");
        headers.put("charset", "utf-8");
        try (HttpResponse httpResponse = HttpUtil.createPost(url)
                .addHeaders(headers)
                .body(JSON.toJSONString(toEnvelope(message)))
                .timeout(timeout)
                .execute()) {
            String responseStr = httpResponse.body();
            if (StringUtils.isBlank(responseStr)) {
                return WechatWorkResult.error("响应为空");
            }
            JSONObject jsonObject = JSON.parseObject(responseStr);
            if (jsonObject == null) {
                return WechatWorkResult.error("响应解析失败: " + responseStr);
            }
            return WechatWorkResult.from(jsonObject);
        } catch (Exception e) {
            log.error("企业微信机器人消息发送失败, url={}", url, e);
            return WechatWorkResult.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 组装企业微信要求的信封格式：{@code {"msgtype": X, X: payload}}。
     * <p>
     * 官方规律：payload 的 key 恒等于 msgtype 的值，因此直接以 {@link IWechatMessage#msgtype()}
     * 作为字段名将 {@link IWechatMessage#payload()} 放入即可。
     * </p>
     */
    private static Map<String, Object> toEnvelope(IWechatMessage message) {
        String msgtype = message.msgtype();
        Map<String, Object> body = new LinkedHashMap<>(2);
        body.put("msgtype", msgtype);
        body.put(msgtype, message.payload());
        return body;
    }

    // ==================== 文本消息 ====================

    /**
     * 发送文本消息
     *
     * @param url     webhook地址
     * @param content 文本内容
     */
    public static WechatWorkResult sendText(String url, String content) {
        WechatWorkResult check = validateText(content);
        if (check != null) {
            return check;
        }
        return send(url, TextMessage.of(content));
    }

    /**
     * 发送文本消息 - 支持@功能
     * <p>
     * mentionedList: 通过userid@群成员，传"@all"表示@所有人
     * mentionedMobileList: 通过手机号@群成员，传"@all"表示@所有人
     * 两者可以单独使用（另一个传null），也可以同时使用
     * </p>
     *
     * @param url                 webhook地址
     * @param content             文本内容
     * @param mentionedList       userid列表，如 Arrays.asList("wangqing", "@all")，可为null
     * @param mentionedMobileList 手机号列表，如 Arrays.asList("13800001111", "@all")，可为null
     */
    public static WechatWorkResult sendText(String url, String content, List<String> mentionedList, List<String> mentionedMobileList) {
        WechatWorkResult check = validateText(content);
        if (check != null) {
            return check;
        }
        return send(url, TextMessage.of(content, mentionedList, mentionedMobileList));
    }

    /**
     * 发送Markdown消息
     */
    public static WechatWorkResult sendMarkdown(String url, String content) {
        WechatWorkResult check = validateMarkdown(content);
        if (check != null) {
            return check;
        }
        return send(url, MarkdownMessage.of(content));
    }

    /**
     * 发送Markdown V2消息 - 支持更丰富的Markdown语法
     * 注意：不支持字体颜色和@群成员语法，客户端4.1.36版本以下显示为纯文本
     */
    public static WechatWorkResult sendMarkdownV2(String url, String content) {
        WechatWorkResult check = validateMarkdown(content);
        if (check != null) {
            return check;
        }
        return send(url, MarkdownV2Message.of(content));
    }

    /**
     * 发送图片消息 - 通过文件路径自动转换
     * <p>
     * 自动读取文件并转换为 base64 和 md5
     * 支持JPG、PNG格式，文件大小不超过2MB
     * </p>
     *
     * @param url      webhook地址
     * @param filePath 图片文件路径
     * @return 发送结果
     */
    public static WechatWorkResult sendImage(String url, String filePath) {
        return sendImage(url, new File(filePath));
    }

    /**
     * 发送图片消息 - 通过文件对象自动转换
     * <p>
     * 自动读取文件并转换为 base64 和 md5
     * 支持JPG、PNG格式，文件大小不超过2MB
     * </p>
     *
     * @param url  webhook地址
     * @param file 图片文件
     * @return 发送结果
     */
    public static WechatWorkResult sendImage(String url, File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return WechatWorkResult.error("图片文件不存在");
        }
        if (file.length() > IMAGE_MAX_SIZE) {
            return WechatWorkResult.error("图片文件大小不能超过2MB");
        }

        byte[] fileBytes = FileUtil.readBytes(file);
        String base64 = Base64.encode(fileBytes);
        String md5 = DigestUtil.md5Hex(fileBytes);
        return sendImage(url, base64, md5);
    }

    /**
     * 发送图片消息
     */
    public static WechatWorkResult sendImage(String url, String base64, String md5) {
        return send(url, ImageMessage.of(base64, md5));
    }

    /**
     * 发送图文消息 - 单条
     */
    public static WechatWorkResult sendNews(String url, WechatNewsItem item) {
        return send(url, NewsMessage.of(item));
    }

    /**
     * 发送图文消息 - 多条
     */
    public static WechatWorkResult sendNews(String url, List<WechatNewsItem> items) {
        WechatWorkResult check = validateNews(items);
        if (check != null) {
            return check;
        }
        return send(url, NewsMessage.of(items));
    }

    /**
     * 发送文件消息
     */
    public static WechatWorkResult sendFile(String url, String mediaId) {
        return send(url, FileMessage.of(mediaId));
    }

    /**
     * 发送语音消息
     *
     * @param mediaId 语音文件的media_id，通过文件上传接口获取
     *              仅支持AMR格式，文件大小不超过2M，播放长度不超过60s
     */
    public static WechatWorkResult sendVoice(String url, String mediaId) {
        return send(url, VoiceMessage.of(mediaId));
    }

    /**
     * 发送模板卡片消息
     */
    public static WechatWorkResult sendTemplateCard(String url, WechatTemplateCard templateCard) {
        return send(url, TemplateCardMessage.of(templateCard));
    }

    // ==================== 文件上传 ====================

    /**
     * 上传文件获取 media_id
     * <p>
     * 文件上传接口：https://qyapi.weixin.qq.com/cgi-bin/webhook/upload_media?key=KEY&type=TYPE
     * media_id 有效期为 3 天
     * </p>
     *
     * @param url  webhook地址
     * @param file 要上传的文件
     * @param type 文件类型：file（普通文件）或 voice（语音文件）
     * @return 上传结果，包含 media_id
     */
    public static WechatWorkResult uploadMedia(String url, File file, String type) {
        return uploadMedia(url, file, type, 0);
    }
    
    /**
     * 上传文件获取 media_id（带超时）
     *
     * @param url     webhook地址
     * @param file    要上传的文件
     * @param type    文件类型：file（普通文件）或 voice（语音文件）
     * @param timeout 超时时间（毫秒），小于等于 0 表示不设置超时
     * @return 上传结果，包含 media_id
     */
    public static WechatWorkResult uploadMedia(String url, File file, String type, int timeout) {
        // 上传前本地校验：存在性 + 大小 + 语音格式
        WechatWorkResult check = validateUpload(file, "voice".equals(type));
        if (check != null) {
            return check;
        }
        String key = extractKeyFromUrl(url);
        if (StringUtils.isBlank(key)) {
            return WechatWorkResult.error("无法从webhook URL中提取key参数");
        }

        String uploadUrl = UPLOAD_BASE_URL + "?key=" + key + "&type=" + type;

        try (HttpResponse httpResponse = HttpUtil.createPost(uploadUrl)
                .form("media", file)
                .timeout(timeout)
                .execute()) {
            String responseStr = httpResponse.body();
            if (StringUtils.isBlank(responseStr)) {
                return WechatWorkResult.error("响应为空");
            }
            JSONObject jsonObject = JSON.parseObject(responseStr);
            if (jsonObject == null) {
                return WechatWorkResult.error("响应解析失败: " + responseStr);
            }
            return WechatWorkResult.from(jsonObject);
        } catch (Exception e) {
            log.error("企业微信机器人文件上传失败, url={}, type={}", uploadUrl, type, e);
            return WechatWorkResult.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传普通文件获取 media_id
     *
     * @param url  webhook地址
     * @param file 要上传的文件
     * @return 上传结果，包含 media_id
     */
    public static WechatWorkResult uploadFile(String url, File file) {
        return uploadMedia(url, file, "file");
    }

    /**
     * 上传普通文件获取 media_id
     *
     * @param url      webhook地址
     * @param filePath 要上传的文件路径
     * @return 上传结果，包含 media_id
     */
    public static WechatWorkResult uploadFile(String url, String filePath) {
        return uploadMedia(url, new File(filePath), "file");
    }

    /**
     * 上传语音文件获取 media_id
     * <p>
     * 仅支持AMR格式，文件大小不超过2M，播放长度不超过60s
     * </p>
     *
     * @param url  webhook地址
     * @param file 要上传的语音文件
     * @return 上传结果，包含 media_id
     */
    public static WechatWorkResult uploadVoice(String url, File file) {
        return uploadMedia(url, file, "voice");
    }

    /**
     * 上传语音文件获取 media_id
     * <p>
     * 仅支持AMR格式，文件大小不超过2M，播放长度不超过60s
     * </p>
     *
     * @param url      webhook地址
     * @param filePath 要上传的语音文件路径
     * @return 上传结果，包含 media_id
     */
    public static WechatWorkResult uploadVoice(String url, String filePath) {
        return uploadMedia(url, new File(filePath), "voice");
    }

    /**
     * 上传文件并发送文件消息
     *
     * @param url  webhook地址
     * @param file 要上传并发送的文件
     * @return 发送结果
     */
    public static WechatWorkResult uploadAndSendFile(String url, File file) {
        WechatWorkResult uploadResult = uploadFile(url, file);
        if (uploadResult == null || !uploadResult.isSuccess()) {
            return uploadResult;
        }
        String mediaId = uploadResult.getMediaId();
        return sendFile(url, mediaId);
    }

    /**
     * 上传文件并发送文件消息
     *
     * @param url      webhook地址
     * @param filePath 要上传并发送的文件路径
     * @return 发送结果
     */
    public static WechatWorkResult uploadAndSendFile(String url, String filePath) {
        WechatWorkResult uploadResult = uploadFile(url, filePath);
        if (uploadResult == null || !uploadResult.isSuccess()) {
            return uploadResult;
        }
        String mediaId = uploadResult.getMediaId();
        return sendFile(url, mediaId);
    }

    /**
     * 上传语音文件并发送语音消息
     * <p>
     * 仅支持AMR格式，文件大小不超过2M，播放长度不超过60s
     * </p>
     *
     * @param url  webhook地址
     * @param file 要上传并发送的语音文件
     * @return 发送结果
     */
    public static WechatWorkResult uploadAndSendVoice(String url, File file) {
        WechatWorkResult uploadResult = uploadVoice(url, file);
        if (uploadResult == null || !uploadResult.isSuccess()) {
            return uploadResult;
        }
        String mediaId = uploadResult.getMediaId();
        return sendVoice(url, mediaId);
    }

    /**
     * 上传语音文件并发送语音消息
     * <p>
     * 仅支持AMR格式，文件大小不超过2M，播放长度不超过60s
     * </p>
     *
     * @param url      webhook地址
     * @param filePath 要上传并发送的语音文件路径
     * @return 发送结果
     */
    public static WechatWorkResult uploadAndSendVoice(String url, String filePath) {
        WechatWorkResult uploadResult = uploadVoice(url, filePath);
        if (uploadResult == null || !uploadResult.isSuccess()) {
            return uploadResult;
        }
        String mediaId = uploadResult.getMediaId();
        return sendVoice(url, mediaId);
    }

    /**
     * 从 webhook URL 中提取 key 参数
     *
     * @param url webhook地址，格式如：https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=xxx
     * @return key 参数值，如果无法提取则返回 null
     */
    private static String extractKeyFromUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return null;
        }
        int keyIndex = url.indexOf("key=");
        if (keyIndex == -1) {
            return null;
        }
        String keyPart = url.substring(keyIndex + 4);
        int ampIndex = keyPart.indexOf("&");
        if (ampIndex != -1) {
            return keyPart.substring(0, ampIndex);
        }
        return keyPart;
    }

    // ==================== 本地参数校验 ====================

    /**
     * 校验文本内容：非空且不超过 2048 字节（UTF-8）
     *
     * @return 校验通过返回 null，否则返回错误结果
     */
    static WechatWorkResult validateText(String content) {
        if (StringUtils.isBlank(content)) {
            return WechatWorkResult.error("文本内容不能为空");
        }
        int bytes = content.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > TEXT_MAX_BYTES) {
            return WechatWorkResult.error("文本内容不能超过" + TEXT_MAX_BYTES + "字节，当前" + bytes + "字节");
        }
        return null;
    }

    /**
     * 校验 markdown / markdown_v2 内容：非空且不超过 4096 字节（UTF-8）
     *
     * @return 校验通过返回 null，否则返回错误结果
     */
    static WechatWorkResult validateMarkdown(String content) {
        if (StringUtils.isBlank(content)) {
            return WechatWorkResult.error("markdown内容不能为空");
        }
        int bytes = content.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > MARKDOWN_MAX_BYTES) {
            return WechatWorkResult.error("markdown内容不能超过" + MARKDOWN_MAX_BYTES + "字节，当前" + bytes + "字节");
        }
        return null;
    }

    /**
     * 校验图文消息条数：1 ~ 8 条
     *
     * @return 校验通过返回 null，否则返回错误结果
     */
    static WechatWorkResult validateNews(List<WechatNewsItem> items) {
        if (items == null || items.isEmpty()) {
            return WechatWorkResult.error("图文消息至少包含1条");
        }
        if (items.size() > NEWS_MAX_ITEMS) {
            return WechatWorkResult.error("图文消息最多" + NEWS_MAX_ITEMS + "条，当前" + items.size() + "条");
        }
        return null;
    }

    /**
     * 校验上传文件：存在性、大小（普通文件≤20MB / 语音≤2MB、且为 AMR）、大于 5 字节
     *
     * @param file  待上传文件
     * @param voice 是否语音类型
     * @return 校验通过返回 null，否则返回错误结果
     */
    private static WechatWorkResult validateUpload(File file, boolean voice) {
        if (file == null || !file.exists() || !file.isFile()) {
            return WechatWorkResult.error("上传文件不存在");
        }
        long size = file.length();
        if (size <= UPLOAD_MIN_BYTES) {
            return WechatWorkResult.error("文件大小必须大于" + UPLOAD_MIN_BYTES + "字节");
        }
        if (voice) {
            if (size > VOICE_MAX_SIZE) {
                return WechatWorkResult.error("语音文件大小不能超过2MB");
            }
            if (!file.getName().toLowerCase().endsWith(".amr")) {
                return WechatWorkResult.error("语音文件仅支持AMR格式");
            }
        } else {
            if (size > FILE_MAX_SIZE) {
                return WechatWorkResult.error("文件大小不能超过20MB");
            }
        }
        return null;
    }
}
