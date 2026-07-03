package com.mx.spring.upload.code;


import com.mx.spring.dev.code.ICode;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: 上传错误码
 */
public enum UploadCode implements ICode {

    /**
     * 文件上传
     */
    UPLOAD_ERROR("MUP00", "MX.CODE.UPLOAD.UPLOAD_ERROR", "文件上传失败:{}"),
    UPLOAD_SIZE_ERROR("MUP01", "MX.CODE.UPLOAD.UPLOAD_SIZE_ERROR", "文件太大"),
    UPLOAD_CONTENT_TYPE_ERROR("MUP03", "MX.CODE.UPLOAD.UPLOAD_CONTENT_TYPE_ERROR", "不允许的文件类型"),
    UPLOAD_LOCAL_CONFIG_ERROR("MUP04", "MX.CODE.UPLOAD.UPLOAD_LOCAL_CONFIG_ERROR", "请检查本地参数配置"),
    UPLOAD_MINIO_CONFIG_ERROR("MUP05", "MX.CODE.UPLOAD.UPLOAD_MINIO_CONFIG_ERROR", "请检查minio参数配置"),
    UPLOAD_QINIU_CONFIG_ERROR("MUP06", "MX.CODE.UPLOAD.UPLOAD_QINIU_CONFIG_ERROR", "请检查七牛参数配置"),
    UPLOAD_TX_CONFIG_ERROR("MUP07", "MX.CODE.UPLOAD.UPLOAD_TX_CONFIG_ERROR", "请检查腾讯参数配置"),
    UPLOAD_ALI_CONFIG_ERROR("MUP08", "MX.CODE.UPLOAD.UPLOAD_ALI_CONFIG_ERROR", "请检查阿里参数配置"),
    UPLOAD_FILE_NOT_EXIST("MUP09", "MX.CODE.UPLOAD.UPLOAD_FILE_NOT_EXIST", "文件不存在");


    private final String code;
    private final String i18nKey;
    private final String msg;

    UploadCode(String code, String i18nKey, String msg) {
        this.code = code;
        this.i18nKey = i18nKey;
        this.msg = msg;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String i18nKey() {
        return i18nKey;
    }

    @Override
    public String msg() {
        return msg;
    }
}
