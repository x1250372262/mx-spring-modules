package com.mx.spring.dev.support.qrcode;

import cn.hutool.core.io.FileUtil;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.config.MxConfig;
import com.mx.spring.dev.exception.MxException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.File;
import java.util.Locale;

/**
 * 二维码接口
 *
 * @author mengxiang
 */
@MxRestController
@RequestMapping("/mx/qrcode")
@RequiredArgsConstructor
public class QrCodeController {

    private final MxConfig mxConfig;

    /**
     * 显示二维码
     */
    @GetMapping("/show/{timeStr}/{fileName}/{format}")
    public ResponseEntity<byte[]> show(@PathVariable String fileName,
                                       @PathVariable String timeStr,
                                       @PathVariable String format,
                                       @RequestParam(defaultValue = "false") boolean attach) {
        String ext = StringUtils.defaultIfBlank(format, "png").toLowerCase(Locale.ROOT);
        String filePath = mxConfig.getQrcode().getFilePath();
        if (StringUtils.isBlank(filePath)
                || !StringUtils.isAlphanumeric(fileName)
                || !StringUtils.isNumeric(timeStr)) {
            throw new MxException("非法参数");
        }
        File qrCodeFile = new File(filePath + File.separator + timeStr, fileName + "." + ext);
        if (!qrCodeFile.exists() || qrCodeFile.length() == 0) {
            return ResponseEntity.notFound().build();
        }
        byte[] data = FileUtil.readBytes(qrCodeFile);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/" + ext))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        (attach ? "attachment" : "inline") + "; filename=\"" + fileName + "." + ext + "\"")
                .body(data);
    }

}
