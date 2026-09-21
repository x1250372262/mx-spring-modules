package com.mx.spring.dev.support.i18n;

import cn.hutool.extra.spring.SpringUtil;
import com.mx.spring.dev.code.ICode;
import com.mx.spring.dev.config.MxConfig;
import com.mx.spring.dev.util.WebUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 国际化帮助类
 */
@Slf4j
public class I18nHelper {

    /**
     * I18N_MAP 的结构是：语言 ➜ (key ➜ value)
     */
    private static final Map<String, Map<String, String>> I18N_MAP = new ConcurrentHashMap<>();

    /**
     * 配置懒加载，避免容器就绪前被引用时初始化失败导致整个类永久不可用
     */
    private static volatile MxConfig.I18n i18n;

    private static MxConfig.I18n i18n() {
        if (i18n == null) {
            i18n = SpringUtil.getBean(MxConfig.class).getI18n();
        }
        return i18n;
    }

    /**
     * 初始化
     */
    public static void init() {
        if (!i18n().isEnabled()) {
            return;
        }
        try {
            IWebmvcI18nConfig iWebmvcI18nConfig = SpringUtil.getBean(IWebmvcI18nConfig.class);
            if (iWebmvcI18nConfig != null) {
                addAll(iWebmvcI18nConfig.getConfig());
            }
        } catch (Exception e) {
            log.warn("没有I18n配置实现类");
        }
    }

    /**
     * 添加一整个语言的数据（覆盖式）
     */
    public static void addLanguage(String language, Map<String, String> keyValues) {
        I18N_MAP.put(language, new ConcurrentHashMap<>(keyValues));
    }

    /**
     * 添加单条 key-value 到指定语言中
     */
    public static void add(String language, String key, String value) {
        I18N_MAP.computeIfAbsent(language, lang -> new ConcurrentHashMap<>())
                .put(key, value);
    }

    /**
     * 添加所有语言的数据（批量导入）
     * map 的结构是：语言 ➜ (key ➜ value)
     */
    public static void addAll(Map<String, Map<String, String>> i18nMap) {
        for (Map.Entry<String, Map<String, String>> entry : i18nMap.entrySet()) {
            addLanguage(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 获取翻译的值
     */
    public static String get(String language, String key) {
        MxConfig.I18n config = i18n();
        Map<String, String> langMap = I18N_MAP.get(language);
        if (langMap == null && config.isOpenFallback()) {
            langMap = I18N_MAP.get(config.getDefaultLanguage());
        }
        if (langMap != null) {
            return langMap.get(key);
        }
        return null;
    }

    /**
     * 判断是否包含某个 key 的翻译
     */
    public static boolean contains(String language, String key) {
        Map<String, String> langMap = I18N_MAP.get(language);
        return langMap != null && langMap.containsKey(key);
    }

    /**
     * 获取当前支持的语言
     */
    public static Set<String> getLanguages() {
        return I18N_MAP.keySet();
    }

    /**
     * 获取某语言下的所有 key
     */
    public static Set<String> getKeys(String language) {
        return Optional.ofNullable(I18N_MAP.get(language))
                .map(Map::keySet)
                .orElse(Collections.emptySet());
    }

    public static String getMsg(String key) {
        if (!i18n().isEnabled()) {
            return null;
        }
        if (StringUtils.isBlank(key)) {
            return null;
        }
        return get(currentLanguage(), key);
    }

    public static String getMsg(String key, String defaultValue) {
        return StringUtils.defaultIfBlank(getMsg(key), defaultValue);
    }

    public static String getMsg(ICode iCode) {
        return getMsg(iCode.i18nKey(), iCode.msg());
    }

    /**
     * 当前请求的语言。非Web线程（定时任务、异步、MQ消费等）没有请求上下文，回退到默认语言
     *
     * @return
     */
    private static String currentLanguage() {
        MxConfig.I18n config = i18n();
        try {
            return StringUtils.defaultIfBlank(WebUtil.getRequest().getHeader(config.getHeaderLanguage()), config.getDefaultLanguage());
        } catch (Exception e) {
            return config.getDefaultLanguage();
        }
    }
}
