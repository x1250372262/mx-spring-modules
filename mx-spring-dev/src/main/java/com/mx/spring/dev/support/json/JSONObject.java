package com.mx.spring.dev.support.json;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mx.spring.dev.exception.MxException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Jackson ObjectNode 的便捷封装，用法类似 hutool 的 JSONObject，支持链式 put
 *
 * @Author: mengxiang.
 */
@Slf4j
public class JSONObject {

    private final ObjectNode node;

    public JSONObject() {
        this.node = JSON.getMapper().createObjectNode();
    }

    JSONObject(ObjectNode node) {
        this.node = node;
    }

    // ==================== 工厂方法 ====================

    public static JSONObject create() {
        return new JSONObject();
    }

    // ==================== put / set ====================

    public JSONObject put(String key, Object value) {
        switch (value) {
            case null -> node.putNull(key);
            case String s -> node.put(key, s);
            case Integer i -> node.put(key, i);
            case Long l -> node.put(key, l);
            case Boolean b -> node.put(key, b);
            case BigDecimal bigDecimal -> node.put(key, bigDecimal);
            case BigInteger bigInteger -> node.put(key, bigInteger);
            case Double v -> node.put(key, v);
            case Float v -> node.put(key, v);
            case byte[] bytes -> node.put(key, bytes);
            case Byte b -> node.put(key, (int) b);
            case JSONObject jsonObj -> node.set(key, jsonObj.node);
            case JSONArray jsonArr -> node.set(key, jsonArr.arrayNode());
            case JsonNode jsonNode -> node.set(key, jsonNode);
            default -> node.putPOJO(key, value);
        }
        return this;
    }

    // ==================== get / 取值 ====================

    public String getStr(String key) {
        return getStr(key, null);
    }

    public String getStr(String key, String defaultValue) {
        JsonNode n = node.get(key);
        if (n != null && !n.isNull()) {
            return n.asText();
        }
        return defaultValue;
    }

    public Integer getInt(String key) {
        return getInt(key, null);
    }

    public Integer getInt(String key, Integer defaultValue) {
        JsonNode n = node.get(key);
        if (n != null && !n.isNull()) {
            return n.asInt();
        }
        return defaultValue;
    }

    public Long getLong(String key) {
        return getLong(key, null);
    }

    public Long getLong(String key, Long defaultValue) {
        JsonNode n = node.get(key);
        if (n != null && !n.isNull()) {
            return n.asLong();
        }
        return defaultValue;
    }

    public Double getDouble(String key) {
        return getDouble(key, null);
    }

    public Double getDouble(String key, Double defaultValue) {
        JsonNode n = node.get(key);
        if (n != null && !n.isNull()) {
            return n.asDouble();
        }
        return defaultValue;
    }

    public BigDecimal getDecimal(String key) {
        return getDecimal(key, null);
    }

    public BigDecimal getDecimal(String key, BigDecimal defaultValue) {
        JsonNode n = node.get(key);
        if (n != null && !n.isNull()) {
            return n.decimalValue();
        }
        return defaultValue;
    }

    public Boolean getBool(String key) {
        return getBool(key, null);
    }

    public Boolean getBool(String key, Boolean defaultValue) {
        JsonNode n = node.get(key);
        if (n != null && !n.isNull()) {
            return n.asBoolean();
        }
        return defaultValue;
    }

    public Byte getByte(String key) {
        return getByte(key, null);
    }


    public Byte getByte(String key, Byte defaultValue) {
        JsonNode n = node.get(key);
        if (n != null && !n.isNull()) {
            return (byte) n.asInt();
        }
        return defaultValue;
    }

    /**
     * 获取二进制 byte 数组（底层自动处理 Base64 解码）
     */
    public byte[] getBytes(String key) {
        JsonNode n = node.get(key);
        if (n == null || n.isNull()) {
            return null;
        }
        try {
            return n.binaryValue();
        } catch (IOException e) {
            throw new MxException("JSON转换失败", e);
        }
    }


    public JSONObject getObj(String key) {
        JsonNode n = node.get(key);
        return n == null || !n.isObject() ? null : new JSONObject((ObjectNode) n);
    }

    public JSONArray getArr(String key) {
        JsonNode n = node.get(key);
        return n == null || !n.isArray() ? null : new JSONArray((ArrayNode) n);
    }

    public boolean containsKey(String key) {
        return node.has(key);
    }

    public JsonNode node(String key) {
        return node.get(key);
    }

    // ==================== remove ====================

    public JSONObject remove(String key) {
        node.remove(key);
        return this;
    }

    // ==================== 转换 ====================

    public String toJsonString() {
        try {
            return JSON.getMapper().writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new MxException("JSON转换失败", e);
        }
    }

    public String toPrettyString() {
        try {
            return JSON.getMapper().writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new MxException("JSON转换失败", e);
        }
    }

    public <T> T toBean(Class<T> clazz) {
        try {
            return JSON.getMapper().treeToValue(node, clazz);
        } catch (JsonProcessingException e) {
            throw new MxException("JSON转换失败", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> toMap() {
        try {
            return JSON.getMapper().treeToValue(node, Map.class);
        } catch (JsonProcessingException e) {
            throw new MxException("JSON转换失败", e);
        }
    }

    @JsonIgnore
    public Set<String> keySet() {
        Set<String> keys = new LinkedHashSet<>();
        node.fieldNames().forEachRemaining(keys::add);
        return keys;
    }

    @JsonIgnore
    public int size() {
        return node.size();
    }

    @JsonIgnore
    public boolean isEmpty() {
        return node.isEmpty();
    }

    // ==================== 内部使用 ====================


    @JsonValue
    public ObjectNode objectNode() {
        return node;
    }

    @Override
    public String toString() {
        return node.toString();
    }
}
