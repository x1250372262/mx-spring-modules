package com.mx.spring.dev.support.json;

import cn.hutool.core.util.ArrayUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: JSON 序列化和反序列化功能
 */
@Slf4j
public class JSON {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static ObjectMapper SKIP_NULL_MAPPER;
    private static ObjectWriter WRITER;
    private static ObjectWriter WRITER_PRETTY;
    private static ObjectWriter WRITER_SKIP_NULL;
    private static ObjectWriter WRITER_SKIP_NULL_PRETTY;

    static {
        MAPPER.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        MAPPER.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        MAPPER.registerModule(new com.fasterxml.jackson.module.blackbird.BlackbirdModule());

        SKIP_NULL_MAPPER = MAPPER.copy();
        SKIP_NULL_MAPPER.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
        refreshWriters();
    }

    private JSON() {
    }

    static ObjectMapper getMapper() {
        return MAPPER;
    }

    private static void refreshWriters() {
        WRITER = MAPPER.writer();
        WRITER_PRETTY = MAPPER.writerWithDefaultPrettyPrinter();
        WRITER_SKIP_NULL = SKIP_NULL_MAPPER.writer();
        WRITER_SKIP_NULL_PRETTY = SKIP_NULL_MAPPER.writerWithDefaultPrettyPrinter();
    }

    /**
     * 将对象转换为美化的 JSON 字符串
     *
     * @param data 要序列化的对象
     * @return 美化的 JSON 字符串
     * @throws RuntimeException 序列化失败时抛出
     */
    public static String toJSONString(Object data, boolean prettyFormat, boolean skipNull) {
        if (data == null) {
            return "null";
        }
        try {
            ObjectWriter writer;
            if (prettyFormat) {
                writer = skipNull ? WRITER_SKIP_NULL_PRETTY : WRITER_PRETTY;
            } else {
                writer = skipNull ? WRITER_SKIP_NULL : WRITER;
            }
            return writer.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败, 数据类型: {}", data.getClass().getName(), e);
            throw new RuntimeException("JSON序列化失败: " + e.getMessage(), e);
        }
    }

    public static String toJSONString(Object data, boolean prettyFormat) {
        return toJSONString(data, prettyFormat, false);
    }

    /**
     * 将对象转换为紧凑的 JSON 字符串（默认输出 null 字段，与 fastjson 一致）
     *
     * @param data 要序列化的对象
     * @return 紧凑的 JSON 字符串
     * @throws RuntimeException 序列化失败时抛出
     */
    public static String toJSONString(Object data) {
        return toJSONString(data, false, false);
    }


    /**
     * 解析 JSON 字符串为 JSONObject（与 fastjson 一致）
     */
    public static JSONObject parseObject(String text) {
        JsonNode node = readTree(text);
        if (node == null || !node.isObject()) {
            return null;
        }
        return new JSONObject((com.fasterxml.jackson.databind.node.ObjectNode) node);
    }

    /**
     * 解析 JSON 字符串为 JSONArray（与 fastjson 一致）
     */
    public static JSONArray parseArray(String text) {
        JsonNode node = readTree(text);
        if (node == null) {
            return JSONArray.create();
        }
        if (!node.isArray()) {
            return null;
        }
        return new JSONArray((com.fasterxml.jackson.databind.node.ArrayNode) node);
    }

    private static JsonNode readTree(String text) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        try {
            return MAPPER.readTree(text);
        } catch (IOException e) {
            log.error("JSON反序列化失败, JSON: {}", text, e);
            throw new RuntimeException("JSON反序列化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 创建一个空的 JsonObj
     */
    public static JSONObject createObj() {
        return JSONObject.create();
    }

    /**
     * 创建一个空的 JsonArr
     */
    public static JSONArray createArr() {
        return JSONArray.create();
    }

    /**
     * 将 JSON 字符串反序列化为对象
     *
     * @param text  JSON 字符串
     * @param clazz 目标类型
     * @return 反序列化后的对象
     * @throws RuntimeException 反序列化失败时抛出
     */
    public static <T> T parseObject(String text, Class<T> clazz) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        try {
            return MAPPER.readValue(text, clazz);
        } catch (IOException e) {
            log.error("JSON反序列化失败, 目标类型: {}, JSON: {}", clazz.getName(), text, e);
            throw new RuntimeException("JSON反序列化失败: " + e.getMessage(), e);
        }
    }


    public static <T> T parseObject(byte[] bytes, Class<T> clazz) {
        if (ArrayUtil.isEmpty(bytes)) {
            return null;
        }
        try {
            return MAPPER.readValue(bytes, clazz);
        } catch (IOException e) {
            log.error("JSON反序列化失败, 目标类型: {}, JSON: {}", clazz.getName(), bytes, e);
            throw new RuntimeException("JSON反序列化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将 JSON 字符串反序列化为复杂类型（如 List、Map）
     *
     * @param json          JSON 字符串
     * @param typeReference 类型引用
     * @return 反序列化后的对象
     * @throws RuntimeException 反序列化失败时抛出
     */
    public static <T> T parseObject(String json, TypeReference<T> typeReference) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            return MAPPER.readValue(json, typeReference);
        } catch (IOException e) {
            log.error("JSON反序列化失败, 目标类型: {}, JSON: {}", typeReference.getType(), json, e);
            throw new RuntimeException("JSON反序列化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将对象转换为字节数组
     *
     * @param data 要序列化的对象
     * @return JSON 字节数组
     * @throws RuntimeException 序列化失败时抛出
     */
    public static byte[] toJSONBytes(Object data) {
        if (data == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsBytes(data);
        } catch (JsonProcessingException e) {
            log.error("JSON字节序列化失败, 数据类型: {}", data.getClass().getName(), e);
            throw new RuntimeException("JSON字节序列化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将JSON格式的字符串转换为指定类型对象的列表
     *
     * @param text  JSON格式的字符串
     * @param clazz 要转换的目标对象类型
     * @return 转换后的对象的列表，如果字符串为空则返回空列表
     * @throws RuntimeException 如果转换过程中发生IO异常，则抛出运行时异常
     */
    public static <T> List<T> parseArray(String text, Class<T> clazz) {
        if (StringUtils.isBlank(text)) {
            return new ArrayList<>();
        }
        try {
            return MAPPER.readValue(text, MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 判断字符串是否为合法 JSON
     *
     * @param str 字符串
     */
    public static boolean isValid(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        try {
            MAPPER.readTree(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断字符串是否为 JSON 对象
     *
     * @param str 字符串
     */
    public static boolean isValidObject(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        try {
            JsonNode node = MAPPER.readTree(str);
            return node.isObject();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 注册 Jackson Module，用于让 JacksonConfig 同步自定义序列化器
     */
    public static void registerModule(com.fasterxml.jackson.databind.Module module) {
        MAPPER.registerModule(module);
        SKIP_NULL_MAPPER.registerModule(module);
        refreshWriters();
    }

    /**
     * 判断字符串是否为 JSON 数组
     *
     * @param str 字符串
     */
    public static boolean isValidArray(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        try {
            JsonNode node = MAPPER.readTree(str);
            return node.isArray();
        } catch (Exception e) {
            return false;
        }
    }

}
