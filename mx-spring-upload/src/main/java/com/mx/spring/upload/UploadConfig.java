package com.mx.spring.upload;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "mx.upload")
public class UploadConfig {
    /**
     * 上传文件大小最大值(字节)，默认 10M
     */
    private long maxSize = 10 * 1024 * 1024;

    /**
     * 允许上传的 contentType 列表，用 | 分割
     */
    private String contentType;

    /**
     * 文件访问的展示 url 地址
     */
    private String showUrl;

    /**
     * 展示 url 类型：statics / dynamic，默认 statics
     */
    private String showUrlType = "statics";

    /**
     * 文件访问前缀
     */
    private String prefix;

    /**
     * 上传适配器类型：local / minio / qiniu / tx / ali，默认 local
     */
    private String type = "local";

    /**
     * 文件上传之后信息存放 json 路径
     */
    private String jsonFilePath;

    /**
     * 是否生成缩略图，默认 false
     */
    private boolean createThumb = false;

    /**
     * 缩略图宽，0 不生成
     */
    private int thumbWidth = 0;

    /**
     * 缩略图高，0 不生成
     */
    private int thumbHeight = 0;

    /**
     * 缩略图清晰度，默认 0.7
     */
    private float thumbQuality = 0.7f;

    /**
     * 本地上传配置
     */
    private Local local = new Local();
    /**
     * minio 上传配置
     */
    private Minio minio = new Minio();
    /**
     * qiniu 上传配置
     */
    private Qiniu qiniu = new Qiniu();
    /**
     * tx 上传配置
     */
    private Tx tx = new Tx();
    /**
     * ali 上传配置
     */
    private Ali ali = new Ali();

    @Data
    public static class Local {
        private String fileStoragePath;
    }

    @Data
    public static class Minio {
        private String accessKey;
        private String secretKey;
        private String bucket;
    }

    @Data
    public static class Qiniu {
        private String accessKey;
        private String secretKey;
        private String bucket;
        private String region;
    }

    @Data
    public static class Tx {
        private String secretId;
        private String secretKey;
        private String bucket;
        private String region;
    }

    @Data
    public static class Ali {
        private String accessKeyId;
        private String accessKeySecret;
        private String endpoint;
        private String bucket;
    }
}
