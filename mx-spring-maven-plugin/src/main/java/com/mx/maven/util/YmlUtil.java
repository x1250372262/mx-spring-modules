package com.mx.maven.util;

import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
public class YmlUtil {

    private static final String YML_PATH = "src/main/resources/application.yml";

    private static volatile Map<String, Object> cache;

    public static Map<String, Object> load() {
        if (cache != null) {
            return cache;
        }
        synchronized (YmlUtil.class) {
            if (cache != null) {
                return cache;
            }
            Path path = Paths.get(System.getProperty("user.dir"), YML_PATH);
            if (!Files.exists(path)) {
                path = Paths.get(System.getProperty("user.dir"), "src/main/resources/application-dev.yml");
                if (!Files.exists(path)) {
                    throw new RuntimeException("找不到 " + YML_PATH + " 或 application-dev.yml");
                }
            }
            Yaml yaml = new Yaml();
            try (InputStream in = new FileInputStream(path.toFile())) {
                Map<String, Object> raw = yaml.load(in);
                cache = raw != null ? raw : Collections.emptyMap();
            } catch (IOException e) {
                throw new RuntimeException("读取 YML 配置失败: " + path, e);
            }
            return cache;
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> getSection(String key) {
        Object value = load();
        for (String part : key.split("\\.")) {
            if (value instanceof Map) {
                value = ((Map<String, Object>) value).get(part);
            } else {
                return Collections.emptyMap();
            }
        }
        return value instanceof Map ? (Map<String, Object>) value : Collections.emptyMap();
    }

    public static String getStr(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

    public static String getStr(Map<String, Object> map, String key, String defaultValue) {
        Object val = map.get(key);
        return val != null ? val.toString() : defaultValue;
    }

    public static boolean getBool(Map<String, Object> map, String key, boolean defaultValue) {
        Object val = map.get(key);
        if (val instanceof Boolean) {
            return (Boolean) val;
        }
        if (val instanceof String) {
            return Boolean.parseBoolean((String) val);
        }
        return defaultValue;
    }
}
