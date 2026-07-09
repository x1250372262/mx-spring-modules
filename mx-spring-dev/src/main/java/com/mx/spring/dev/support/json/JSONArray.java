package com.mx.spring.dev.support.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Jackson ArrayNode 的便捷封装，用法类似 hutool 的 JSONArray
 *
 * @Author: mengxiang.
 */
public class JSONArray implements Iterable<JSONObject> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ArrayNode node;

    public JSONArray() {
        this.node = MAPPER.createArrayNode();
    }

    JSONArray(ArrayNode node) {
        this.node = node;
    }

    public static JSONArray create() {
        return new JSONArray();
    }

    // ==================== add ====================

    public JSONArray add(Object value) {
        switch (value) {
            case null -> node.addNull();
            case String s -> node.add(s);
            case Integer i -> node.add(i);
            case Long l -> node.add(l);
            case Boolean b -> node.add(b);
            case Double v -> node.add(v);
            case JSONObject jsonObj -> node.add(jsonObj.objectNode());
            case JSONArray jsonArr -> node.add(jsonArr.arrayNode());
            case JsonNode jsonNode -> node.add(jsonNode);
            default -> node.addPOJO(value);
        }
        return this;
    }

    // ==================== get ====================

    public JSONObject getObj(int index) {
        JsonNode n = node.get(index);
        return n == null || !n.isObject() ? null : new JSONObject((ObjectNode) n);
    }

    public JSONArray getArr(int index) {
        JsonNode n = node.get(index);
        return n == null || !n.isArray() ? null : new JSONArray((ArrayNode) n);
    }

    public String getStr(int index) {
        JsonNode n = node.get(index);
        return n == null || n.isNull() ? null : n.asText();
    }

    public Integer getInt(int index) {
        JsonNode n = node.get(index);
        return n == null || n.isNull() ? null : n.asInt();
    }

    public Long getLong(int index) {
        JsonNode n = node.get(index);
        return n == null || n.isNull() ? null : n.asLong();
    }

    // ==================== 转换 ====================

    public String toJsonString() {
        return node.toString();
    }

    public <T> List<T> toList(Class<T> clazz) {
        try {
            return MAPPER.readValue(node.toString(),
                    MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Object> toList() {
        List<Object> list = new ArrayList<>();
        for (JsonNode n : node) {
            if (n.isNull()) {
                list.add(null);
            } else if (n.isTextual()) {
                list.add(n.asText());
            } else if (n.isInt()) {
                list.add(n.asInt());
            } else if (n.isLong()) {
                list.add(n.asLong());
            } else if (n.isBoolean()) {
                list.add(n.asBoolean());
            } else if (n.isDouble()) {
                list.add(n.asDouble());
            } else if (n.isObject()) {
                list.add(new JSONObject((ObjectNode) n));
            } else if (n.isArray()) {
                list.add(new JSONArray((ArrayNode) n));
            } else {
                list.add(n);
            }
        }
        return list;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public Iterator<JSONObject> iterator() {
        return StreamSupport.stream(node.spliterator(), false)
                .filter(JsonNode::isObject)  // 过滤掉非对象节点
                .map(n -> new JSONObject((ObjectNode) n)) // 转换为 JSONObject
                .iterator();
    }

    public int size() {
        return node.size();
    }

    ArrayNode arrayNode() {
        return node;
    }

    @Override
    public String toString() {
        return node.toString();
    }
}
