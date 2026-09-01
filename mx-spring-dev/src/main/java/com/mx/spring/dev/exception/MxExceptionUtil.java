package com.mx.spring.dev.exception;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.code.ICode;
import com.mx.spring.dev.support.i18n.I18nHelper;
import org.aspectj.weaver.Lint;

import java.util.List;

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

    public static MxException error(String msg) {
        return new MxException(Code.ERROR, msg);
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

    public static void assertAffected(int result) {
        if (result <= 0) {
            throw error();
        }
    }

    public static void assertAffected(int result, ICode code) {
        if (result <= 0) {
            throw new MxException(code);
        }
    }

    public static void assertAffected(int result, ICode code, String msg) {
        if (result <= 0) {
            throw new MxException(code, msg);
        }
    }

    public static void assertAffected(boolean result) {
        if (!result) {
            throw error();
        }
    }

    public static void assertAffected(boolean result, ICode code) {
        if (!result) {
            throw new MxException(code);
        }
    }

    public static void assertAffected(boolean result, ICode code, String msg) {
        if (!result) {
            throw new MxException(code, msg);
        }
    }

    public static void assertAffected(Object result) {
        if (result == null) {
            throw error();
        }
    }

    public static void assertAffected(Object result, ICode code) {
        if (result == null) {
            throw new MxException(code);
        }
    }

    public static void assertAffected(Object result, ICode code, String msg) {
        if (result == null) {
            throw new MxException(code, msg);
        }
    }

    public static void assertAffected(List<?> result) {
        if (CollUtil.isEmpty(result)) {
            throw error();
        }
    }

    public static void assertAffected(List<?> result, ICode code) {
        if (CollUtil.isEmpty(result)) {
            throw new MxException(code);
        }
    }

    public static void assertAffected(List<?> result, ICode code, String msg) {
        if (CollUtil.isEmpty(result)) {
            throw new MxException(code, msg);
        }
    }

    public static void assertAffected(int[] result) {
        if (ArrayUtil.isEmpty(result)) {
            throw error();
        }
    }

    public static void assertAffected(int[] result, ICode code) {
        if (ArrayUtil.isEmpty(result)) {
            throw new MxException(code);
        }
    }

    public static void assertAffected(Lint[] result, ICode code, String msg) {
        if (ArrayUtil.isEmpty(result)) {
            throw new MxException(code, msg);
        }
    }

}
