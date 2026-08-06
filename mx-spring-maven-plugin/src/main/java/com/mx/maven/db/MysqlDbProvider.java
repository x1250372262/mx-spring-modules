package com.mx.maven.db;

import com.mx.maven.bean.ColumnInfo;
import com.mx.maven.bean.TableMeta;
import com.mx.maven.util.DbUtil;
import com.mx.maven.util.PrintUtil;
import org.apache.commons.lang3.StringUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.fusesource.jansi.Ansi.Color.*;

public class MysqlDbProvider implements DbProvider {

    private static final Map<String, String> JDBC_TYPE_MAP = new LinkedHashMap<>();

    static {
        JDBC_TYPE_MAP.put("TINYINT", "TINYINT");
        JDBC_TYPE_MAP.put("SMALLINT", "SMALLINT");
        JDBC_TYPE_MAP.put("MEDIUMINT", "INTEGER");
        JDBC_TYPE_MAP.put("INT", "INTEGER");
        JDBC_TYPE_MAP.put("INTEGER", "INTEGER");
        JDBC_TYPE_MAP.put("BIGINT", "BIGINT");
        JDBC_TYPE_MAP.put("FLOAT", "FLOAT");
        JDBC_TYPE_MAP.put("DOUBLE", "DOUBLE");
        JDBC_TYPE_MAP.put("REAL", "DOUBLE");
        JDBC_TYPE_MAP.put("DECIMAL", "DECIMAL");
        JDBC_TYPE_MAP.put("NUMERIC", "DECIMAL");
        JDBC_TYPE_MAP.put("CHAR", "CHAR");
        JDBC_TYPE_MAP.put("VARCHAR", "VARCHAR");
        JDBC_TYPE_MAP.put("TINYTEXT", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("TEXT", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("MEDIUMTEXT", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("LONGTEXT", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("DATE", "DATE");
        JDBC_TYPE_MAP.put("TIME", "TIME");
        JDBC_TYPE_MAP.put("YEAR", "DATE");
        JDBC_TYPE_MAP.put("DATETIME", "TIMESTAMP");
        JDBC_TYPE_MAP.put("TIMESTAMP", "TIMESTAMP");
        JDBC_TYPE_MAP.put("BIT", "BIT");
        JDBC_TYPE_MAP.put("BINARY", "BINARY");
        JDBC_TYPE_MAP.put("VARBINARY", "VARBINARY");
        JDBC_TYPE_MAP.put("TINYBLOB", "BLOB");
        JDBC_TYPE_MAP.put("BLOB", "BLOB");
        JDBC_TYPE_MAP.put("MEDIUMBLOB", "BLOB");
        JDBC_TYPE_MAP.put("LONGBLOB", "BLOB");
        JDBC_TYPE_MAP.put("JSON", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("ENUM", "VARCHAR");
        JDBC_TYPE_MAP.put("SET", "VARCHAR");
    }

    @Override
    public String getDefaultDriverClass() {
        return "com.mysql.cj.jdbc.Driver";
    }

    @Override
    public List<String> getTableNames(Connection conn) {
        try {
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

    @Override
    public TableMeta getTableMeta(Connection conn, String dbName, String tableName) {
        Map<String, ColumnInfo> tableFields = new LinkedHashMap<>();
        List<String> pkFields = new ArrayList<>();
        try {
            DatabaseMetaData dbMetaData = conn.getMetaData();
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
            try (Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
                 ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName)) {
                ResultSetMetaData rsMetaData = rs.getMetaData();
                for (int idx = 1; idx <= rsMetaData.getColumnCount(); idx++) {
                    try (ResultSet column = dbMetaData.getColumns(dbName, dbMetaData.getUserName(),
                            tableName, rsMetaData.getColumnName(idx))) {
                        if (column.next()) {
                            boolean nullable = ResultSetMetaData.columnNullable == rsMetaData.isNullable(idx);
                            String jdbcClassName = rsMetaData.getColumnClassName(idx);
                            String javaType = DbUtil.fixTimeType(jdbcClassName);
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

    @Override
    public String toJdbcType(String mysqlType) {
        if (StringUtils.isBlank(mysqlType)) {
            return "VARCHAR";
        }
        String upper = mysqlType.toUpperCase().replace(" UNSIGNED", "").trim();
        int paren = upper.indexOf('(');
        if (paren > 0) {
            upper = upper.substring(0, paren);
        }
        return JDBC_TYPE_MAP.getOrDefault(upper, upper);
    }
}
