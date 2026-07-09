package com.mx.spring.dev.support.event;

import cn.hutool.core.convert.Convert;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/9.
 * @Time: 17:29.
 * @Description:
 */
public class MxBaseEvent extends ApplicationEvent {
    private final Map<String, Object> extraData;

    public MxBaseEvent(Object source) {
        super(source);
        this.extraData = new HashMap<>();
    }

    public MxBaseEvent put(String key, Object value) {
        if (StringUtils.isNotBlank(key) && value != null) {
            this.extraData.put(key, value);
        }
        return this;
    }

    /**
     * 批量写入数据
     */
    public MxBaseEvent putAll(Map<String, Object> map) {
        if (map != null) {
            this.extraData.putAll(map);
        }
        return this;
    }

    public Map<String, Object> getAll() {
        return extraData;
    }

    public Object get(String key) {
        return extraData.get(key);
    }

    /**
     * 获取 String
     */
    public String getString(String key) {
        return Convert.toStr(get(key));
    }

    /**
     * 获取 Long
     */
    public Long getLong(String key) {
        return Convert.toLong(get(key));
    }

    /**
     * 获取 Integer
     */
    public Integer getInteger(String key) {
        return Convert.toInt(get(key));
    }

    /**
     * 获取 Boolean
     */
    public Boolean getBoolean(String key) {
        return Convert.toBool(get(key));
    }

    /**
     * 获取 List
     */
    public <T> List<T> getList(String key, Class<T> clazz) {
        return Convert.toList(clazz, get(key));
    }

    /**
     * 获取 Bean (泛型强转)
     */
    @SuppressWarnings("unchecked")
    public <T> T getBean(String key, Class<T> clazz) {
        Object value = get(key);
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    /**
     * 判断是否包含某个 key
     */
    public boolean containsKey(String key) {
        return extraData.containsKey(key);
    }
}
