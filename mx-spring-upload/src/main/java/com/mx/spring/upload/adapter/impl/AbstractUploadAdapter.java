package com.mx.spring.upload.adapter.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.upload.UploadConfig;
import com.mx.spring.upload.adapter.IUploadAdapter;
import com.mx.spring.upload.bean.FileInfo;
import com.mx.spring.upload.bean.Upload;
import com.mx.spring.upload.enums.ShowUrlTypeEnum;
import lombok.Setter;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.mx.spring.upload.code.UploadCode.UPLOAD_CONTENT_TYPE_ERROR;
import static com.mx.spring.upload.code.UploadCode.UPLOAD_SIZE_ERROR;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 抽象上传文件
 */
@Setter
public abstract class AbstractUploadAdapter implements IUploadAdapter {

    protected UploadConfig config;

    private static String getMimeType(String ext) {
        if (StringUtils.isBlank(ext)) {
            return "application/octet-stream";
        }
        return switch (ext.toLowerCase()) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "bmp" -> "image/bmp";
            case "webp" -> "image/webp";
            case "svg" -> "image/svg+xml";
            case "mp4" -> "video/mp4";
            case "avi" -> "video/x-msvideo";
            case "mov" -> "video/quicktime";
            case "mp3" -> "audio/mpeg";
            case "wav" -> "audio/wav";
            case "pdf" -> "application/pdf";
            case "txt" -> "text/plain";
            case "html" -> "text/html";
            case "json" -> "application/json";
            case "xml" -> "application/xml";
            case "zip" -> "application/zip";
            default -> "application/octet-stream";
        };
    }

    @Override
    public MxResult upload(File file) throws Exception {
        MxResult checkResult = checkConfig();
        if (!checkResult.code().equals(Code.SUCCESS.code())) {
            return checkResult;
        }
        FileInfo fileInfo = buildFileInfo(file);
        if (fileInfo.getFileSize() > config.getMaxSize()) {
            return MxResult.create(UPLOAD_SIZE_ERROR);
        }
        if (CollUtil.isNotEmpty(getContentTypeList()) && !getContentTypeList().contains(fileInfo.getType())) {
            return MxResult.create(UPLOAD_CONTENT_TYPE_ERROR);
        }
        if (fileInfo.getUpload() != null) {
            return MxResult.okData(fileInfo.getUpload());
        }
        MxResult saveResult = saveFile(file, fileInfo);
        if (!saveResult.code().equals(Code.SUCCESS.code())) {
            return saveResult;
        }
        String newFileName = fileInfo.getNewFileName();
        String showUrl = getShowUrl() + newFileName;
        String thumbUrl = null;
        if (config.isCreateThumb()) {
            Thumbnails.Builder<BufferedImage> thumbBuilder = createThumb(file, fileInfo.getType(), fileInfo.getExtName());
            if (thumbBuilder != null) {
                String hash = fileInfo.getHash();
                String thumbFileName = newFileName.replace(hash + ".", hash + "_thumb.");
                String thumbName = thumbFileName.substring(thumbFileName.lastIndexOf('/') + 1);
                File tempFile = File.createTempFile("mxUpload", thumbName);
                thumbBuilder.toFile(tempFile);
                FileInfo thumbFileInfo = buildFileInfo(tempFile);
                thumbFileInfo.setNewFileName(thumbFileName);
                thumbFileInfo.setType(fileInfo.getType());
                saveFile(tempFile, thumbFileInfo);
                thumbUrl = getShowUrl() + thumbFileName;
                FileUtil.del(tempFile);
            }
        }
        Upload upload = cacheUpload(fileInfo, buildUrl(showUrl), buildUrl(thumbUrl));
        return MxResult.okData(upload);
    }

    private java.util.List<String> getContentTypeList() {
        String ct = config.getContentType();
        if (StringUtils.isBlank(ct)) {
            return java.util.Collections.emptyList();
        }
        return java.util.Arrays.asList(ct.split("\\|"));
    }

    private String buildUrl(String url) {
        if (StringUtils.isNotBlank(url) && ShowUrlTypeEnum.DYNAMIC.getValue().equals(config.getShowUrlType())) {
            int lastDot = url.lastIndexOf('.');
            if (lastDot > 0) {
                String ext = url.substring(lastDot + 1);
                url = url.substring(0, lastDot) + "/" + ext;
            }
        }
        return url;
    }

    /**
     * 检查配置
     *
     * @return
     */
    protected abstract MxResult checkConfig();

    /**
     * 保存文件
     *
     * @param srcFile
     * @param fileInfo
     * @return
     */
    protected abstract MxResult saveFile(File srcFile, FileInfo fileInfo);

    /**
     * 获取显示地址
     *
     * @return
     */
    protected abstract String getShowUrl();

    protected String defaultShowUrl() {
        String showUrl = config.getShowUrl();
        if (StringUtils.isNotBlank(showUrl) && !showUrl.endsWith("/")) {
            showUrl += "/";
        }
        if (StringUtils.isNotBlank(config.getPrefix())) {
            showUrl += config.getPrefix() + "/";
        }
        return showUrl;
    }

    protected Upload getUpload(String type, String hash) {
        String jsonFilePath = config.getJsonFilePath();
        if (StringUtils.isBlank(jsonFilePath)) {
            return null;
        }
        File hashFile = new File(jsonFilePath + File.separator + type, hash + ".json");
        if (!hashFile.exists()) {
            return null;
        }
        try {
            String json = Files.readString(hashFile.toPath());
            return JSON.parseObject(json, Upload.class);
        } catch (IOException e) {
            return null;
        }
    }

    protected Upload cacheUpload(FileInfo fileInfo, String url, String thumbUrl) {
        Upload upload = new Upload(fileInfo.getHash(), fileInfo.getFileName(), fileInfo.getExtName(),
                url, thumbUrl, fileInfo.getResourcePath(), fileInfo.getFileSize(),
                fileInfo.getType(), true, System.currentTimeMillis());
        String jsonFilePath = config.getJsonFilePath();
        if (StringUtils.isBlank(jsonFilePath)) {
            return upload;
        }
        File hashFile = new File(jsonFilePath + File.separator + upload.getType(), upload.getHash() + ".json");
        if (hashFile.exists()) {
            upload.setFresh(false);
            return upload;
        }
        FileUtil.writeString(JSON.toJSONString(upload), hashFile, StandardCharsets.UTF_8);
        return upload;
    }

    protected String getNewFileName(String type, String hash, String extName) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return StrUtil.format("{}/{}/{}.{}", type, date, hash, extName);
    }

    protected String getResourcePath(String type) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return StrUtil.format("{}/{}", type, date);
    }

    private FileInfo buildFileInfo(File file) throws Exception {
        String hash = DigestUtil.md5Hex(FileUtil.readBytes(file));
        String fileName = file.getName();
        String extName = FileUtil.extName(fileName);
        String type = getMimeType(extName);
        Upload upload = getUpload(type, hash);
        String newFileName = getNewFileName(type, hash, extName);
        String resourcePath = getResourcePath(type);
        return new FileInfo(hash, file.length(), fileName, extName, type, upload, newFileName,
                resourcePath, FileUtil.getInputStream(file));
    }

    protected Thumbnails.Builder<BufferedImage> createThumb(File file, String type, String extName) throws Exception {
        String resourceType = StringUtils.substringBefore(type, "/").toUpperCase();
        if (!"IMAGE".equals(resourceType)) {
            return null;
        }
        int w = Math.max(config.getThumbWidth(), 0);
        int h = Math.max(config.getThumbHeight(), 0);
        if (w == 0 || h == 0) {
            return null;
        }
        BufferedImage src = ImageIO.read(file);
        if (src == null) {
            return null;
        }
        if (src.getWidth() < w || src.getHeight() < h) {
            return null;
        }
        return Thumbnails.of(src).size(w, h).outputQuality(config.getThumbQuality());
    }
}
