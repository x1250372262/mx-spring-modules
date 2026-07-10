package com.mx.spring.dev.exception;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.code.ICode;
import com.mx.spring.dev.support.i18n.I18nHelper;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/8.
 * @Time: 12:30.
 * @Description:
 */
public class MxExceptionUtil {

    public static MxException create(ICode code) {
        return new MxException(code);
    }

    public static MxException create(ICode code, String msg) {
        return new MxException(code, msg);
    }

    public static MxException noData() {
        return new MxException(Code.NO_DATA);
    }

    public static MxException error() {
        return new MxException(Code.ERROR);
    }

    public static MxException sameName() {
        String i18nMsg = I18nHelper.getMsg(Code.FIELDS_EXISTS.i18nKey(), Code.FIELDS_EXISTS.msg());
        return new MxException(Code.FIELDS_EXISTS, StrUtil.format(i18nMsg, "名称"), false);
    }

    public static MxException sameData(String msg) {
        String i18nMsg = I18nHelper.getMsg(Code.FIELDS_EXISTS.i18nKey(), Code.FIELDS_EXISTS.msg());
        return new MxException(Code.FIELDS_EXISTS, StrUtil.format(i18nMsg, msg), false);
    }

    public static MxException noVersion() {
        return new MxException(Code.VERSION_NOT_SAME);
    }

    /**
     * 检测 MyBatis 影响行数，小于等于 0 直接抛异常
     */
    public static void assertAffected(int rows) {
        if (rows <= 0) {
            throw error();
        }
    }

    public static void assertAffected(int rows, ICode code) {
        if (rows <= 0) {
            throw new MxException(code);
        }
    }

    public static void assertAffected(int rows, ICode code, String msg) {
        if (rows <= 0) {
            throw new MxException(code, msg);
        }
    }

    /**
     * 检测 MyBatis 影响行数，小于等于 0 直接抛异常
     */
    public static void assertAffected(boolean isSuccess) {
        if (!isSuccess) {
            throw error();
        }
    }

    public static void assertAffected(boolean isSuccess, ICode code) {
        if (!isSuccess) {
            throw new MxException(code);
        }
    }

    public static void assertAffected(boolean isSuccess, ICode code, String msg) {
        if (!isSuccess) {
            throw new MxException(code, msg);
        }
    }

}
