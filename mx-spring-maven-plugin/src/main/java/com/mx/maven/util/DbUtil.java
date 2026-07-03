package com.mx.maven.util;

import com.mx.maven.bean.ColumnInfo;
import com.mx.maven.bean.TableMeta;
import org.apache.commons.lang3.StringUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.fusesource.jansi.Ansi.Color.*;

/**
 * 数据库工具类
 */
public class DbUtil {

    /**
     * 连接数据库
     *
     * @param driverClass
     * @param url
     * @param user
     * @param password
     * @return
     * @throws Exception
     */
    public static Connection connection(String driverClass, String url, String user, String password) throws Exception {
        Class.forName(driverClass);
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * 获取所有表名
     *
     * @param driverClass
     * @param url
     * @param user
     * @param password
     * @return
     */
    public static List<String> getTableNames(String driverClass, String url, String user, String password) {
        try (Connection conn = connection(driverClass, url, user, password)) {
            DatabaseMetaData metaData = conn.getMetaData();
            List<String> tableNames = new ArrayList<>();
            try (ResultSet rs = metaData.getTables(conn.getCatalog(), "root", null, new String[]{"TABLE"})) {
                while (rs.next()) {
                    tableNames.add(rs.getString("TABLE_NAME"));
                }
            }
            return tableNames;
        } catch (Exception e) {
            throw new RuntimeException("获取数据库表名失败", e);
        }
    }

    /**
     * 修复时间类型
     *
     * @param jdbcClassName
     * @return
     */
    private static String fixTimeType(String jdbcClassName) {
        if (StringUtils.isBlank(jdbcClassName)) {
            return "java.lang.String";
        }
        return switch (jdbcClassName) {
            case "java.sql.Timestamp" -> "java.time.LocalDateTime";
            case "java.sql.Date" -> "java.time.LocalDate";
            case "java.sql.Time" -> "java.time.LocalTime";
            default -> jdbcClassName;
        };
    }

    /**
     * 获取表元数据
     *
     * @param dbName
     * @param tableName
     * @param driverClass
     * @param url
     * @param user
     * @param password
     * @return
     */
    public static TableMeta getTableMeta(String dbName, String tableName,
                                         String driverClass, String url, String user, String password) {
        Map<String, ColumnInfo> tableFields = new LinkedHashMap<>();
        List<String> pkFields = new ArrayList<>();
        try (Connection connection = connection(driverClass, url, user, password)) {
            DatabaseMetaData dbMetaData = connection.getMetaData();
            PrintUtil.out(YELLOW, "数据库: " + dbName + "  表名: " + tableName);

            try (ResultSet rs = dbMetaData.getPrimaryKeys(dbName, dbMetaData.getUserName(), tableName)) {
                if (rs == null) {
                    PrintUtil.out(RED, tableName + " 无主键，跳过");
                    return null;
                }
                while (rs.next()) {
                    pkFields.add(rs.getString(4).toLowerCase());
                }
            }
            if (pkFields.isEmpty()) {
                PrintUtil.out(RED, tableName + " 无主键，跳过");
                return null;
            }

            PrintUtil.out(GREEN, ">>> 列名称 / SQL类型 / Java类型 / 主键 / 备注 / 可空");
            try (Statement stmt = connection.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
                 ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName)) {
                ResultSetMetaData rsMetaData = rs.getMetaData();
                for (int idx = 1; idx <= rsMetaData.getColumnCount(); idx++) {
                    try (ResultSet column = dbMetaData.getColumns(dbName, dbMetaData.getUserName(),
                            tableName, rsMetaData.getColumnName(idx))) {
                        if (column.next()) {
                            boolean nullable = ResultSetMetaData.columnNullable == rsMetaData.isNullable(idx);
                            String jdbcClassName = rsMetaData.getColumnClassName(idx);
                            String javaType = fixTimeType(jdbcClassName);
                            tableFields.put(rsMetaData.getColumnName(idx).toLowerCase(),
                                    new ColumnInfo(rsMetaData.getColumnName(idx).toLowerCase(),
                                            javaType,
                                            column.getString("TYPE_NAME"),
                                            column.getString("REMARKS"), nullable));
                            PrintUtil.out(GREEN, "--> " + rsMetaData.getColumnName(idx).toLowerCase()
                                    + "\t" + column.getString("TYPE_NAME")
                                    + "\t" + javaType
                                    + "\t" + pkFields.contains(rsMetaData.getColumnName(idx).toLowerCase())
                                    + "\t" + column.getString("REMARKS")
                                    + "\t" + nullable);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("获取数据库表元数据失败", e);
        }
        return new TableMeta(pkFields, tableFields);
    }
}
