package com.mx.spring.workrobot.bean;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/10/16.
 * @description: 模板卡片消息内容对象
 */
@Data
public class WechatTemplateCard implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 模板卡片类型
     * text_notice: 文本通知模版卡片
     * news_notice: 图文展示模版卡片
     */
    @JsonProperty("card_type")
    private String cardType;

    /**
     * 卡片来源样式信息
     */
    private Source source;

    /**
     * 消息标题
     */
    @JsonProperty("main_title")
    private MainTitle mainTitle;

    /**
     * 关键数据样式（文本通知模版卡片）
     */
    @JsonProperty("emphasis_content")
    private EmphasisContent emphasisContent;

    /**
     * 引用文献样式
     */
    @JsonProperty("quote_area")
    private QuoteArea quoteArea;

    /**
     * 图片样式（图文展示模版卡片必填）
     */
    @JsonProperty("card_image")
    private CardImage cardImage;

    /**
     * 左图右文样式（图文展示模版卡片）
     */
    @JsonProperty("image_text_area")
    private ImageTextArea imageTextArea;

    /**
     * 卡片二级垂直内容（图文展示模版卡片）
     */
    @JsonProperty("vertical_content_list")
    private List<VerticalContent> verticalContentList;

    /**
     * 二级普通文本，建议不超过112个字
     */
    @JsonProperty("sub_title_text")
    private String subTitleText;

    /**
     * 二级标题+文本列表
     */
    @JsonProperty("horizontal_content_list")
    private List<HorizontalContent> horizontalContentList;

    /**
     * 跳转指引样式的列表
     */
    @JsonProperty("jump_list")
    private List<Jump> jumpList;

    /**
     * 整体卡片的点击跳转事件
     */
    @JsonProperty("card_action")
    private CardAction cardAction;

    /**
     * 卡片来源样式
     */
    @Data
    public static class Source implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 来源图片的url
         */
        @JsonProperty("icon_url")
        private String iconUrl;

        /**
         * 来源图片的描述，建议不超过13个字
         */
        private String desc;

        /**
         * 来源文字的颜色，目前支持：0(灰色) 1(黑色) 2(红色) 3(绿色) 4(蓝色) 5(橙色)
         */
        @JsonProperty("desc_color")
        private Integer descColor;
    }

    /**
     * 消息标题
     */
    @Data
    public static class MainTitle implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 标题，建议不超过26个字
         */
        private String title;

        /**
         * 标题辅助信息，建议不超过30个字
         */
        private String desc;
    }

    /**
     * 关键数据样式
     */
    @Data
    public static class EmphasisContent implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 关键数据样式的数据内容，建议不超过10个字
         */
        private String title;

        /**
         * 关键数据样式的数据描述内容，建议不超过15个字
         */
        private String desc;
    }

    /**
     * 二级标题+文本列表
     */
    @Data
    public static class HorizontalContent implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 二级标题，建议不超过5个字
         */
        private String keyname;

        /**
         * 二级文本，建议不超过26个字
         */
        private String value;

        /**
         * 链接类型，0表示不跳转，1表示跳转url，2表示文件附件，3表示点击跳转成员详情
         */
        private Integer type;

        /**
         * 跳转链接的url（type=1时必填）
         */
        private String url;

        /**
         * 附件的media_id（type=2时必填）
         */
        @JsonProperty("media_id")
        private String mediaId;

        /**
         * 成员详情的userid（type=3时必填）
         */
        private String userid;
    }

    /**
     * 跳转指引
     */
    @Data
    public static class Jump implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 跳转链接类型，0表示不跳转，1表示跳转url，2表示跳转小程序
         */
        private Integer type;

        /**
         * 跳转链接的url
         */
        private String url;

        /**
         * 跳转链接的小程序appid
         */
        private String appid;

        /**
         * 跳转链接的小程序pagepath
         */
        private String pagepath;

        /**
         * 跳转链接样式的文案，建议不超过13个字
         */
        private String title;
    }

    /**
     * 卡片点击事件
     */
    @Data
    public static class CardAction implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 点击事件类型，1表示跳转url，2表示跳转小程序
         */
        private Integer type;

        /**
         * 跳转链接的url
         */
        private String url;

        /**
         * 跳转链接的小程序appid
         */
        private String appid;

        /**
         * 跳转链接的小程序pagepath
         */
        private String pagepath;
    }

    /**
     * 引用文献样式
     */
    @Data
    public static class QuoteArea implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 引用文献样式区域点击事件，0或不填代表没有点击事件，1代表跳转url，2代表跳转小程序
         */
        private Integer type;

        /**
         * 点击跳转的url（type=1时必填）
         */
        private String url;

        /**
         * 点击跳转的小程序的appid（type=2时必填）
         */
        private String appid;

        /**
         * 点击跳转的小程序的pagepath（type=2时选填）
         */
        private String pagepath;

        /**
         * 引用文献样式的标题
         */
        private String title;

        /**
         * 引用文献样式的引用文案
         */
        @JsonProperty("quote_text")
        private String quoteText;
    }

    /**
     * 图片样式（图文展示模版卡片）
     */
    @Data
    public static class CardImage implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 图片的url
         */
        private String url;

        /**
         * 图片的宽高比，宽高比要小于2.25，大于1.3，不填该参数默认1.3
         */
        @JsonProperty("aspect_ratio")
        private Double aspectRatio;
    }

    /**
     * 左图右文样式（图文展示模版卡片）
     */
    @Data
    public static class ImageTextArea implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 左图右文样式区域点击事件，0或不填代表没有点击事件，1代表跳转url，2代表跳转小程序
         */
        private Integer type;

        /**
         * 点击跳转的url（type=1时必填）
         */
        private String url;

        /**
         * 点击跳转的小程序的appid（type=2时必填）
         */
        private String appid;

        /**
         * 点击跳转的小程序的pagepath（type=2时选填）
         */
        private String pagepath;

        /**
         * 左图右文样式的标题
         */
        private String title;

        /**
         * 左图右文样式的描述
         */
        private String desc;

        /**
         * 左图右文样式的图片url
         */
        @JsonProperty("image_url")
        private String imageUrl;
    }

    /**
     * 卡片二级垂直内容（图文展示模版卡片）
     */
    @Data
    public static class VerticalContent implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 卡片二级标题，建议不超过26个字
         */
        private String title;

        /**
         * 二级普通文本，建议不超过112个字
         */
        private String desc;
    }
}
