package com.mx.spring.dev.support.qrcode;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.mx.spring.dev.config.MxConfig;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.qrcode.bean.QrCodeResult;
import com.mx.spring.dev.util.DateTimeUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;

/**
 * 二维码生成工厂
 *
 * @author mengxiang
 */
@Component
@Getter
@RequiredArgsConstructor
@ConditionalOnClass(name = "com.google.zxing.qrcode.decoder.ErrorCorrectionLevel")
public class QrCodeFactory {

    private final MxConfig mxConfig;
    private File logoFile;
    private int logoImageSize;
    private int borderWidth;
    private Color borderColor;
    private Color backgroundColor;
    private boolean isAddLogo = false;
    private boolean isRegenerate = false;


    public QrCodeFactory setLogo(File logoFile, int logoImageSize, int borderWidth, Color borderColor, Color backgroundColor) {
        this.logoFile = logoFile;
        this.logoImageSize = logoImageSize;
        this.borderWidth = borderWidth;
        this.borderColor = borderColor;
        this.backgroundColor = backgroundColor;
        this.isAddLogo = true;
        return this;
    }


    public QrCodeFactory setRegenerate(boolean isRegenerate) {
        this.isRegenerate = isRegenerate;
        return this;
    }

    public QrCodeResult create(String content, String characterSet, int width, int height, int margin,ErrorCorrectionLevel level, String format) {
        String filePath = mxConfig.getQrcode().getFilePath();
        if (StrUtil.isBlank(content)) {
            throw new MxException("二维码内容不能为空");
        }
        if (StrUtil.isBlank(filePath)) {
            throw new MxException("二维码保存路径未配置：mx.config.qrcode.file-path");
        }
        characterSet = StrUtil.isNotBlank(characterSet) ? characterSet : CharsetUtil.UTF_8;
        width = width > 0 ? width : 300;
        height = height > 0 ? height : 300;
        margin = margin > 0 ? margin : 1;
        format = StrUtil.isBlank(format) ? "png" : format;
        level = level != null ? level : ErrorCorrectionLevel.L;

        String fileName = DigestUtil.md5Hex(content.concat(characterSet)
                .concat(String.valueOf(width))
                .concat(String.valueOf(height))
                .concat(String.valueOf(margin))
                .concat(level.name()).concat(format));
        String timeStr = DateTimeUtil.formatTime(System.currentTimeMillis(), "yyyyMMdd");
        File qrCodeDirectory = new File(filePath, timeStr);
        FileUtil.mkdir(qrCodeDirectory);
        File qrCodeFile = new File(qrCodeDirectory, fileName.concat(".").concat(format));

        if (!qrCodeFile.exists() || isRegenerate) {
            Charset charset = CharsetUtil.charset(characterSet);
            QrConfig config = QrConfig.create()
                    .setCharset(charset)
                    .setWidth(width)
                    .setHeight(height)
                    .setMargin(margin)
                    .setErrorCorrection(level);
            if (isAddLogo && logoFile != null) {
                try {
                    config.setImg(ImageIO.read(logoFile));
                } catch (IOException e) {
                    throw new MxException("二维码logo图片读取失败", e);
                }
            }
            QrCodeUtil.generate(content, config, qrCodeFile);
        }

        QrCodeResult qrCodeResult = new QrCodeResult();
        qrCodeResult.setQrCodeFile(qrCodeFile);
        String qrCodeUrl;
        String webUrl = mxConfig.getQrcode().getWebUrl();
        if (StrUtil.isNotBlank(webUrl)) {
            qrCodeUrl = webUrl + "/" + timeStr + "/" + qrCodeFile.getName();
        } else {
            qrCodeUrl = "mx/qrcode/show/" + timeStr + "/" + fileName + "/" + format;
        }
        qrCodeResult.setQrCodeUrl(qrCodeUrl);
        return qrCodeResult;
    }

    public QrCodeResult create(String content, int width, int height, int margin,ErrorCorrectionLevel level, String format){
        return create(content, CharsetUtil.UTF_8, width, height, margin, level, format);
    }

    public QrCodeResult create(String content, int width, int height, int margin, String format){
        return create(content, width, height, margin, null, format);
    }

    public QrCodeResult create(String content, int width, int height, int margin){
        return create(content, width, height, margin, null);
    }

    public QrCodeResult create(String content, int width, int height){
        return create(content, width, height, 0);
    }

    public QrCodeResult create(String content, int width){
        return create(content, width, 0);
    }

    public QrCodeResult create(String content) throws Exception {
        return create(content, 0);
    }

}
