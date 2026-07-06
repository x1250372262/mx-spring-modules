package com.mx.spring.dev.result;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mx.spring.dev.code.Code;
import com.mx.spring.dev.code.ICode;
import com.mx.spring.dev.result.jackson.MxResultSerializer;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.dev.support.json.JSON;
import org.apache.commons.lang3.ObjectUtils;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 通用请求结果
 */
@JsonSerialize(using = MxResultSerializer.class)
public class MxResult implements Serializable {

    private String code;

    private String msg;

    private Map<String, Object> attrs = new HashMap<>();

    /** 是否跳过 null 字段，默认 true */
    private boolean skipNull = true;

    public MxResult(String code) {
        this.code = code;
    }

    public MxResult(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public MxResult() {
    }

    @JsonIgnore
    public boolean isSuccess() {
        return Code.SUCCESS.code().equals(code());
    }

    public static MxResult create() {
        return new MxResult();
    }

    public static MxResult create(String code) {
        return new MxResult(code);
    }

    public static MxResult create(String code, String msg) {
        return new MxResult(code, msg);
    }

    public static MxResult create(ICode iCode) {
        return create(iCode.code()).msg(I18nHelper.getMsg(iCode.i18nKey(), iCode.msg()));
    }

    public static MxResult create(ICode iCode, String msg) {
        return create(iCode.code()).msg(msg);
    }

    /**
     * 根据参数返回成功还是失败
     */
    public static MxResult result(boolean result) {
        return result ? ok() : fail();
    }

    /**
     * 根据参数返回成功还是失败
     */
    public static MxResult result(Object object) {
        return object != null ? ok() : fail();
    }

    /**
     * 根据参数返回成功还是失败
     */
    public static MxResult result(int result) {
        return result >= 1 ? ok() : fail();
    }

    /**
     * 根据参数返回成功还是失败
     */
    public static MxResult result(List<?> list) {
        return CollUtil.isNotEmpty(list) ? ok() : fail();
    }

    /**
     * 根据参数返回成功还是失败
     */
    public static MxResult result(int[] result) {
        if (result != null && result.length > 0) {
            return MxResult.ok();
        }
        return MxResult.fail();
    }

    /**
     * 成功result
     */
    public static MxResult ok() {
        return MxResult.create(Code.SUCCESS);
    }

    /**
     * /**
     * 失败result
     */
    public static MxResult fail() {
        return MxResult.create(Code.ERROR);
    }

    public static MxResult okData(Object data) {
        return ok().data(data);
    }

    public static MxResult failData(Object data) {
        return fail().data(data);
    }


    public static MxResult sameName() {
        String i18nMsg = I18nHelper.getMsg(Code.FIELDS_EXISTS.i18nKey(), Code.FIELDS_EXISTS.msg());
        return MxResult.create(Code.FIELDS_EXISTS.code()).msg(StrUtil.format(i18nMsg, "名称"));
    }

    public static MxResult sameData(String msg) {
        String i18nMsg = I18nHelper.getMsg(Code.FIELDS_EXISTS.i18nKey(), Code.FIELDS_EXISTS.msg());
        return MxResult.create(Code.FIELDS_EXISTS.code()).msg(StrUtil.format(i18nMsg, msg));
    }

    public static MxResult noVersion() {
        return MxResult.create(Code.VERSION_NOT_SAME);
    }

    public static MxResult noData() {
        return MxResult.create(Code.NO_DATA);
    }

    public static MxResult noLogin() {
        return MxResult.create(Code.NOT_LOGIN);
    }

    public static boolean checkVersion(Object var1, Object var2) {
        return !Objects.equals(var1, var2);
    }

    public String toJson() {
        return JSON.toJSONString(this);
    }

    @JsonProperty
    public String code() {
        return code;
    }

    public MxResult code(String code) {
        this.code = code;
        return this;
    }

    @JsonProperty
    public String msg() {
        return msg;
    }

    public MxResult msg(String msg) {
        this.msg = msg;
        return this;
    }

    @JsonIgnore
    public boolean isSkipNull() {
        return skipNull;
    }

    public MxResult skipNull(boolean skipNull) {
        this.skipNull = skipNull;
        return this;
    }

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public Map<String, Object> attrs() {
        return attrs;
    }

    public MxResult attrs(Map<String, Object> attrs) {
        this.attrs = attrs;
        return this;
    }

    @SuppressWarnings("unchecked")
    public <T> T attr(String attrKey) {
        return (T) this.attrs.get(attrKey);
    }

    public MxResult attr(String attrKey, Object attrValue) {
        this.attrs.put(attrKey, attrValue);
        return this;
    }

    public MxResult attr(String attrKey, Object attrValue, Object defaultValue) {
        this.attrs.put(attrKey, ObjectUtils.getIfNull(attrValue, defaultValue));
        return this;
    }

    public MxResult data(Object attrValue) {
        this.attrs.put("data", attrValue);
        return this;
    }

    @SuppressWarnings("unchecked")
    public <T> T data() {
        return (T) this.attrs.get("data");
    }
}
