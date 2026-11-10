package com.ceshi.app.controller;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.FileUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.annotation.NoLogin;
import com.mx.spring.workrobot.WorkRobotSender;
import com.mx.spring.workrobot.message.TextMessage;
import com.mx.spring.workrobot.message.IWechatMessage;
import com.mx.spring.workrobot.bean.WechatNewsItem;
import com.mx.spring.workrobot.bean.WechatTemplateCard;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/10/29.
 * @Description: 企业微信机器人 WorkRobotSender 全方法测试控制器。
 * <p>
 * 每个发送/上传方法都提供了独立接口，便于逐个验证。robot 参数留空则使用默认机器人；
 * path 参数留空则使用 demo 目录下的示例文件。{@link WorkRobotSender} 直接返回标准
 * {@link MxResult}（成功→00000，mediaId 放入 data，企业微信协议错误码原样透出），控制器直接透传。
 * 仅为手动测试用，验证完成后可删除本类。
 * </p>
 */
@MxRestController
@RequestMapping("/work-robot")
@NoLogin
@RequiredArgsConstructor
public class WorkRobotController {

    /**
     * 示例图片（JPG）
     */
    private static final String IMG_PATH = "/Users/xujianpeng/ideaProject/zijixiangmu/最新维护/spring/mx-spring-modules/mx-spring-app/demo/upload/file/image/jpeg/2026/07/06/c5ad55c9910b09a610132d53c6358a56.jpg";
    /**
     * 示例普通文件（xlsx）
     */
    private static final String FILE_PATH = "/Users/xujianpeng/ideaProject/zijixiangmu/最新维护/spring/mx-spring-modules/mx-spring-app/demo/file/base.xlsx";

    private final WorkRobotSender sender;

    // ==================== 元信息 ====================

    @GetMapping("/robots")
    public MxResult robots() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("defaultRobot", sender.defaultRobot());
        data.put("robotNames", sender.robotNames());
        return MxResult.okData(data);
    }

    // ==================== 通用发送 send(message) ====================

    @GetMapping("/send/message")
    public MxResult sendGeneric(@RequestParam(required = false) String robot,
                                @RequestParam(defaultValue = "通用发送测试") String content) {
        IWechatMessage message = TextMessage.of(content);
        // robot 为空 -> send(message)；否则 -> send(robot, message)
        return StringUtils.isBlank(robot)
                ? sender.send(message)
                : sender.send(robot, message);
    }

    // ==================== 文本消息 ====================

    @GetMapping("/text")
    public MxResult text(@RequestParam(defaultValue = "默认机器人文本测试") String content) {
        return sender.sendText(content);
    }

    @GetMapping("/text/robot")
    public MxResult textRobot(@RequestParam String robot,
                              @RequestParam(defaultValue = "指定机器人文本测试") String content) {
        return sender.sendText(robot, content);
    }

    @GetMapping("/text/at")
    public MxResult textAt(@RequestParam(required = false) String robot,
                           @RequestParam(defaultValue = "@所有人测试") String content) {
        // sendText(robot, content, mentionedList, mentionedMobileList)
        return sender.sendText(robot, content, Collections.singletonList("@all"), null);
    }

    // ==================== Markdown ====================

    @GetMapping("/markdown")
    public MxResult markdown() {
        return sender.sendMarkdown(sampleMarkdown());
    }

    @GetMapping("/markdown/robot")
    public MxResult markdownRobot(@RequestParam String robot) {
        return sender.sendMarkdown(robot, sampleMarkdown());
    }

    @GetMapping("/markdown/v2")
    public MxResult markdownV2() {
        return sender.sendMarkdownV2(sampleMarkdownV2());
    }

    @GetMapping("/markdown/v2/robot")
    public MxResult markdownV2Robot(@RequestParam String robot) {
        return sender.sendMarkdownV2(robot, sampleMarkdownV2());
    }

    // ==================== 图片 ====================

    @GetMapping("/image")
    public MxResult image() {
        return sender.sendImage(new File(IMG_PATH));
    }

    @GetMapping("/image/robot")
    public MxResult imageRobot(@RequestParam String robot) {
        return sender.sendImage(robot, new File(IMG_PATH));
    }

    @GetMapping("/image/base64")
    public MxResult imageBase64() {
        String[] b64md5 = encodeImage();
        return sender.sendImage(b64md5[0], b64md5[1]);
    }

    @GetMapping("/image/base64/robot")
    public MxResult imageBase64Robot(@RequestParam String robot) {
        String[] b64md5 = encodeImage();
        return sender.sendImage(robot, b64md5[0], b64md5[1]);
    }

    // ==================== 图文 ====================

    @GetMapping("/news")
    public MxResult news() {
        return sender.sendNews(buildNewsItem("中秋节礼品领取"));
    }

    @GetMapping("/news/robot")
    public MxResult newsRobot(@RequestParam String robot) {
        return sender.sendNews(robot, buildNewsItem("中秋节礼品领取"));
    }

    @GetMapping("/news/list")
    public MxResult newsList() {
        return sender.sendNews(buildNewsList());
    }

    @GetMapping("/news/list/robot")
    public MxResult newsListRobot(@RequestParam String robot) {
        return sender.sendNews(robot, buildNewsList());
    }

    // ==================== 文件 / 语音消息（需 media_id）====================

    @GetMapping("/file")
    public MxResult file(@RequestParam(required = false) String mediaId) {
        return sender.sendFile(safeMediaId(mediaId));
    }

    @GetMapping("/file/robot")
    public MxResult fileRobot(@RequestParam String robot, @RequestParam(required = false) String mediaId) {
        return sender.sendFile(robot, safeMediaId(mediaId));
    }

    @GetMapping("/voice")
    public MxResult voice(@RequestParam(required = false) String mediaId) {
        return sender.sendVoice(safeMediaId(mediaId));
    }

    @GetMapping("/voice/robot")
    public MxResult voiceRobot(@RequestParam String robot, @RequestParam(required = false) String mediaId) {
        return sender.sendVoice(robot, safeMediaId(mediaId));
    }

    // ==================== 模板卡片 ====================

    /**
     * 文本通知模板卡片（text_notice）- 默认机器人
     */
    @GetMapping("/template-card")
    public MxResult templateCard() {
        return sender.sendTemplateCard(buildTextNoticeCard());
    }

    @GetMapping("/template-card/robot")
    public MxResult templateCardRobot(@RequestParam String robot) {
        return sender.sendTemplateCard(robot, buildTextNoticeCard());
    }

    /**
     * 图文展示模板卡片（news_notice）- 默认机器人
     */
    @GetMapping("/template-card/news-notice")
    public MxResult templateCardNewsNotice() {
        return sender.sendTemplateCard(buildNewsNoticeCard());
    }

    @GetMapping("/template-card/news-notice/robot")
    public MxResult templateCardNewsNoticeRobot(@RequestParam String robot) {
        return sender.sendTemplateCard(robot, buildNewsNoticeCard());
    }

    // ==================== 文件上传（仅获取 media_id）====================

    @GetMapping("/upload/file")
    public MxResult uploadFile() {
        return sender.uploadFile(new File(FILE_PATH));
    }

    @GetMapping("/upload/file/robot")
    public MxResult uploadFileRobot(@RequestParam String robot) {
        return sender.uploadFile(robot, new File(FILE_PATH));
    }

    @GetMapping("/upload/file/path")
    public MxResult uploadFilePath(@RequestParam(required = false) String robot,
                                   @RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadFile(nameOr(robot), path);
    }

    @GetMapping("/upload/voice")
    public MxResult uploadVoice(@RequestParam(defaultValue = FILE_PATH) String path) {
        // 默认用 xlsx 触发“语音仅支持AMR”校验；传入真实 .amr 文件路径可正常上传
        return sender.uploadVoice(new File(path));
    }

    @GetMapping("/upload/voice/robot")
    public MxResult uploadVoiceRobot(@RequestParam String robot,
                                     @RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadVoice(robot, new File(path));
    }

    @GetMapping("/upload/voice/path")
    public MxResult uploadVoicePath(@RequestParam(required = false) String robot,
                                    @RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadVoice(nameOr(robot), path);
    }

    // ==================== 上传并发送 ====================

    @GetMapping("/upload-send/file")
    public MxResult uploadSendFile() {
        return sender.uploadAndSendFile(new File(FILE_PATH));
    }

    @GetMapping("/upload-send/file/robot")
    public MxResult uploadSendFileRobot(@RequestParam String robot,
                                        @RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadAndSendFile(robot, new File(path));
    }

    @GetMapping("/upload-send/file/path")
    public MxResult uploadSendFilePath(@RequestParam(required = false) String robot,
                                       @RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadAndSendFile(nameOr(robot), path);
    }

    @GetMapping("/upload-send/voice")
    public MxResult uploadSendVoice(@RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadAndSendVoice(new File(path));
    }

    @GetMapping("/upload-send/voice/robot")
    public MxResult uploadSendVoiceRobot(@RequestParam String robot,
                                         @RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadAndSendVoice(robot, new File(path));
    }

    @GetMapping("/upload-send/voice/path")
    public MxResult uploadSendVoicePath(@RequestParam(required = false) String robot,
                                        @RequestParam(defaultValue = FILE_PATH) String path) {
        return sender.uploadAndSendVoice(nameOr(robot), path);
    }

    // ==================== 限流演示 ====================

    /**
     * 连发多次以触发“每分钟 20 条”限流（n 建议 > 20）
     */
    @GetMapping("/flood")
    public MxResult flood(@RequestParam(defaultValue = "25") int n) {
        List<MxResult> results = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            results.add(sender.sendText("限流测试 #" + i));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", n);
        data.put("successCount", results.stream().filter(MxResult::isSuccess).count());
        results.stream().filter(r -> !r.isSuccess()).findFirst().ifPresent(r -> data.put("firstFail", r.msg()));
        return MxResult.okData(data);
    }

    // ==================== 参数校验演示 ====================

    /**
     * 超长文本触发 2048 字节校验
     */
    @GetMapping("/overflow/text")
    public MxResult overflowText() {
        return sender.sendText(StringUtils.repeat("A", 2049));
    }

    /**
     * 超过 8 条图文触发校验
     */
    @GetMapping("/overflow/news")
    public MxResult overflowNews() {
        List<WechatNewsItem> items = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            items.add(buildNewsItem("第" + i + "条"));
        }
        return sender.sendNews(items);
    }

    /**
     * 指定一个不存在的机器人，触发 ROBOT_NOT_CONFIGURED 错误码
     */
    @GetMapping("/error/not-configured")
    public MxResult errorNotConfigured() {
        return sender.sendText("not-exist-robot", "这条应该失败");
    }

    // ==================== 内部构造辅助 ====================

    private String nameOr(String robot) {
        return StringUtils.isBlank(robot) ? sender.defaultRobot() : robot;
    }

    private String safeMediaId(String mediaId) {
        return StringUtils.isBlank(mediaId) ? "PLACEHOLDER_MEDIA_ID" : mediaId;
    }

    private String[] encodeImage() {
        byte[] bytes = FileUtil.readBytes(new File(IMG_PATH));
        return new String[]{Base64.encode(bytes), DigestUtil.md5Hex(bytes)};
    }

    private String sampleMarkdown() {
        return "## 机器人测试\n> 来自 mx-spring-work-robot\n时间: 2026-10-29";
    }

    private String sampleMarkdownV2() {
        return "# Markdown V2 测试\n- 列表项1\n- 列表项2\n\n**加粗文本**\n\n> 引用内容";
    }

    private WechatNewsItem buildNewsItem(String title) {
        WechatNewsItem item = new WechatNewsItem();
        item.setTitle(title);
        item.setDescription("今年中秋节公司有豪礼相送");
        item.setUrl("https://work.weixin.qq.com");
        item.setPicurl("https://res.mail.qq.com/node/ww/wwopenmng/images/independent/doc/test_pic_msg1.png");
        return item;
    }

    private List<WechatNewsItem> buildNewsList() {
        return Arrays.asList(buildNewsItem("图文1"), buildNewsItem("图文2"));
    }

    private WechatTemplateCard buildTextNoticeCard() {
        WechatTemplateCard card = new WechatTemplateCard();
        card.setCardType("text_notice");

        WechatTemplateCard.Source source = new WechatTemplateCard.Source();
        source.setDesc("mx-spring-work-robot");
        source.setDescColor(1);
        card.setSource(source);

        WechatTemplateCard.MainTitle mainTitle = new WechatTemplateCard.MainTitle();
        mainTitle.setTitle("欢迎使用企业微信机器人");
        mainTitle.setDesc("文本通知模板卡片测试");
        card.setMainTitle(mainTitle);

        WechatTemplateCard.EmphasisContent emphasis = new WechatTemplateCard.EmphasisContent();
        emphasis.setTitle("100");
        emphasis.setDesc("关键数据");
        card.setEmphasisContent(emphasis);

        card.setSubTitleText("这是一条文本通知模板卡片");

        WechatTemplateCard.HorizontalContent hc = new WechatTemplateCard.HorizontalContent();
        hc.setKeyname("邀请人");
        hc.setValue("张三");
        card.setHorizontalContentList(Collections.singletonList(hc));

        WechatTemplateCard.Jump jump = new WechatTemplateCard.Jump();
        jump.setType(1);
        jump.setTitle("企微官网");
        jump.setUrl("https://work.weixin.qq.com");
        card.setJumpList(Collections.singletonList(jump));

        WechatTemplateCard.CardAction action = new WechatTemplateCard.CardAction();
        action.setType(1);
        action.setUrl("https://work.weixin.qq.com");
        card.setCardAction(action);
        return card;
    }

    /**
     * 图文展示模板卡片（news_notice）：card_type=news_notice，card_image 必填。
     */
    private WechatTemplateCard buildNewsNoticeCard() {
        WechatTemplateCard card = new WechatTemplateCard();
        card.setCardType("news_notice");

        WechatTemplateCard.Source source = new WechatTemplateCard.Source();
        source.setDesc("mx-spring-work-robot");
        source.setDescColor(3);
        card.setSource(source);

        WechatTemplateCard.MainTitle mainTitle = new WechatTemplateCard.MainTitle();
        mainTitle.setTitle("图文展示模板卡片");
        mainTitle.setDesc("news_notice 测试");
        card.setMainTitle(mainTitle);

        // card_image（news_notice 必填）
        WechatTemplateCard.CardImage cardImage = new WechatTemplateCard.CardImage();
        cardImage.setUrl("https://wework.qpic.cn/wwpic/354393_4zpkKXd7SrGMvfg_1629280616/0");
        cardImage.setAspectRatio(2.0);
        card.setCardImage(cardImage);

        // 左图右文样式
        WechatTemplateCard.ImageTextArea imageTextArea = new WechatTemplateCard.ImageTextArea();
        imageTextArea.setType(1);
        imageTextArea.setUrl("https://work.weixin.qq.com");
        imageTextArea.setTitle("左图右文标题");
        imageTextArea.setDesc("这是左图右文的描述");
        imageTextArea.setImageUrl("https://wework.qpic.cn/wwpic/354393_4zpkKXd7SrGMvfg_1629280616/0");
        card.setImageTextArea(imageTextArea);

        // 二级垂直内容
        WechatTemplateCard.VerticalContent vc = new WechatTemplateCard.VerticalContent();
        vc.setTitle("惊喜红包等你来拿");
        vc.setDesc("下载企业微信还能抢红包！");
        card.setVerticalContentList(Collections.singletonList(vc));

        // 二级标题+文本
        WechatTemplateCard.HorizontalContent hc = new WechatTemplateCard.HorizontalContent();
        hc.setKeyname("邀请人");
        hc.setValue("张三");
        card.setHorizontalContentList(Collections.singletonList(hc));

        // 跳转指引
        WechatTemplateCard.Jump jump = new WechatTemplateCard.Jump();
        jump.setType(1);
        jump.setTitle("企微官网");
        jump.setUrl("https://work.weixin.qq.com");
        card.setJumpList(Collections.singletonList(jump));

        // card_action（必填）
        WechatTemplateCard.CardAction action = new WechatTemplateCard.CardAction();
        action.setType(1);
        action.setUrl("https://work.weixin.qq.com");
        card.setCardAction(action);
        return card;
    }
}
