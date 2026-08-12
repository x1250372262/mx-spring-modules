package com.ceshi.app.i18n;

import com.mx.spring.dev.support.i18n.IWebmvcI18nConfig;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/12.
 * @Time: 09:47.
 * @Description:
 */
@Component
public class TestWebmvcI18nConfig implements IWebmvcI18nConfig {
    @Override
    public Map<String, Map<String, String>> getConfig() {
        Map<String,Map<String,String>> map = new HashMap<>();
        Map<String,String> zhMap = new HashMap<>();
        Map<String,String> enMap = new HashMap<>();
        zhMap.put("name.not.empty","中文名称不能为空");
        zhMap.put("name.size.chang","中文名称不能超过6");
        zhMap.put("age.not.empty","中文年龄不能为空");
        zhMap.put("ids.not.empty","中文ids不能为空");

        enMap.put("name.not.empty","name is not null");
        enMap.put("name.size.chang","name is size 6");
        enMap.put("age.not.empty","age is not null");
        enMap.put("ids.not.empty","ids is not null");

        map.put("zh",zhMap);
        map.put("en",enMap);
        return map;
    }
}
