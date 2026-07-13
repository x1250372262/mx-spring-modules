package com.mx.spring.upload.web.controller;

import cn.hutool.core.io.FileUtil;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.upload.UploadService;
import com.mx.spring.upload.code.UploadCode;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 上传文件控制器
 */
@MxRestController
@RequestMapping("/mx/upload")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/push")
    public MxResult push(@NotNull(message = "文件不能为空") @RequestParam(required = false) MultipartFile file) throws Exception {
        File tempFile = File.createTempFile("mxUpload", file.getOriginalFilename());
        try {
            file.transferTo(tempFile);
            return uploadService.upload(tempFile);
        } finally {
            for (int i = 0; i < 3; i++) {
                if (FileUtil.del(tempFile)) {
                    break;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
//            FileUtil.del(tempFile);
        }
    }

    @GetMapping("/show/{type}/{subType}/{year}/{month}/{day}/{hash}/{ext}")
    public void show(@PathVariable String type, @PathVariable String subType,
                     @PathVariable String year, @PathVariable String month,
                     @PathVariable String day, @PathVariable String hash,
                     @PathVariable String ext,
                     String attachName,
                     HttpServletResponse response) throws IOException {
        File file = uploadService.getLocalFile(type, subType, year, month, day, hash, ext);
        if (!file.exists()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, I18nHelper.getMsg(UploadCode.UPLOAD_FILE_NOT_EXIST.i18nKey(), UploadCode.UPLOAD_FILE_NOT_EXIST.msg()));
            return;
        }
        if (attachName != null) {
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachName + "." + ext + "\"");
        }
        response.setContentType(Files.probeContentType(file.toPath()));
        Files.copy(file.toPath(), response.getOutputStream());
    }
}
