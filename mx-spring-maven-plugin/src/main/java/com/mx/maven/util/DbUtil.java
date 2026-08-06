package com.mx.maven.util;

import org.apache.commons.lang3.StringUtils;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * 数据库连接工具
 */
public class DbUtil {

    public static Connection connection(String driverClass, String url, String user, String password) throws Exception {
        Class.forName(driverClass);
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * 修复 JDBC 返回的 Java 类型，避免非预期的 Short/Byte 等
     */
    public static String fixTimeType(String jdbcClassName) {
        if (StringUtils.isBlank(jdbcClassName)) {
            return "java.lang.String";
        }
        return switch (jdbcClassName) {
            case "java.sql.Timestamp" -> "java.time.LocalDateTime";
            case "java.sql.Date" -> "java.time.LocalDate";
            case "java.sql.Time" -> "java.time.LocalTime";
            case "java.lang.Short" -> "java.lang.Integer";
            case "java.lang.Byte" -> "java.lang.Integer";
            default -> jdbcClassName;
        };
    }
}
