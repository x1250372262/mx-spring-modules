package com.mx.spring.dev.support.i18n;

import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 国际化文件接口
 */
public interface IWebmvcI18nConfig {

    /**
     * 获取配置
     *
     * @return
     */
    Map<String, Map<String, String>> getConfig();
}
