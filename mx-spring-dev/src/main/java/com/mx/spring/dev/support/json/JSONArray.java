package com.mx.spring.dev.support.json;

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

    public JSONArray add(JSONObject value) {
        if (value == null) {
            node.addNull();
        } else {
            node.add(value.objectNode());
        }
        return this;
    }

    // ==================== get ====================

    public JSONObject get(int index) {
        JsonNode n = node.get(index);
        return n == null || !n.isObject() ? null : new JSONObject((ObjectNode) n);
    }

    // ==================== 转换 ====================

    public String toJsonString() {
        return node.toString();
    }

    public <T> List<T> toList(Class<T> clazz) {
        List<T> list = new ArrayList<>();
        for (JSONObject obj : this) {
            list.add(obj.toBean(clazz));
        }
        return list;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public Iterator<JSONObject> iterator() {
        return StreamSupport.stream(node.spliterator(), false)
                // 过滤掉非对象节点
                .filter(JsonNode::isObject)
                // 转换为 JSONObject
                .map(n -> new JSONObject((ObjectNode) n))
                .iterator();
    }

    public static void main(String[] args) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", "1");
        jsonObject.put("age", "2");
        JSONArray jsonArray = new JSONArray();
        jsonArray.add(jsonObject);
        for (JSONObject json : jsonArray) {
            System.out.println(json.getStr("name"));
            System.out.println(json.getStr("age"));
        }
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
