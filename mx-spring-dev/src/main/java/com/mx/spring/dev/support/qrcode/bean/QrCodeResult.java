package com.mx.spring.dev.support.qrcode.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.File;
import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QrCodeResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private File qrCodeFile;

    private String qrCodeUrl;
}
