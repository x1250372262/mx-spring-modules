package com.mx.spring.dev.support.json;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;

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

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ObjectNode node;

    public JSONObject() {
        this.node = MAPPER.createObjectNode();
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
            case JSONObject jsonObj -> node.set(key, jsonObj.node);
            case JSONArray jsonArr -> node.set(key, jsonArr.arrayNode());
            case JsonNode jsonNode -> node.set(key, jsonNode);
            default -> node.putPOJO(key, value);
        }
        return this;
    }

    // ==================== get / 取值 ====================

    public String getStr(String key) {
        JsonNode n = node.get(key);
        return n == null || n.isNull() ? null : n.asText();
    }

    public String getStr(String key, String defaultValue) {
        String v = getStr(key);
        return v != null ? v : defaultValue;
    }

    public Integer getInt(String key) {
        JsonNode n = node.get(key);
        return n == null || n.isNull() ? null : n.asInt();
    }

    public Long getLong(String key) {
        JsonNode n = node.get(key);
        return n == null || n.isNull() ? null : n.asLong();
    }

    public Boolean getBool(String key) {
        JsonNode n = node.get(key);
        return n == null || n.isNull() ? null : n.asBoolean();
    }

    public BigDecimal getDecimal(String key) {
        JsonNode n = node.get(key);
        if (n == null || n.isNull()) {
            return null;
        }
        return n.decimalValue();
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
        return node.toString();
    }

    public String toPrettyString() {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T toBean(Class<T> clazz) {
        try {
            return MAPPER.treeToValue(node, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> toMap() {
        try {
            return MAPPER.treeToValue(node, Map.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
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
