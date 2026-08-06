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

public class ClickHouseDbProvider implements DbProvider {

    private static final Map<String, String> JDBC_TYPE_MAP = new LinkedHashMap<>();

    static {
        JDBC_TYPE_MAP.put("INT8", "TINYINT");
        JDBC_TYPE_MAP.put("INT16", "SMALLINT");
        JDBC_TYPE_MAP.put("INT32", "INTEGER");
        JDBC_TYPE_MAP.put("INT64", "BIGINT");
        JDBC_TYPE_MAP.put("UINT8", "TINYINT");
        JDBC_TYPE_MAP.put("UINT16", "INTEGER");
        JDBC_TYPE_MAP.put("UINT32", "BIGINT");
        JDBC_TYPE_MAP.put("UINT64", "BIGINT");
        JDBC_TYPE_MAP.put("FLOAT32", "FLOAT");
        JDBC_TYPE_MAP.put("FLOAT64", "DOUBLE");
        JDBC_TYPE_MAP.put("STRING", "VARCHAR");
        JDBC_TYPE_MAP.put("FIXEDSTRING", "VARCHAR");
        JDBC_TYPE_MAP.put("DATE", "DATE");
        JDBC_TYPE_MAP.put("DATE32", "DATE");
        JDBC_TYPE_MAP.put("DATETIME", "TIMESTAMP");
        JDBC_TYPE_MAP.put("DATETIME64", "TIMESTAMP");
        JDBC_TYPE_MAP.put("DECIMAL", "DECIMAL");
        JDBC_TYPE_MAP.put("BOOL", "BIT");
        JDBC_TYPE_MAP.put("BOOLEAN", "BIT");
        JDBC_TYPE_MAP.put("UUID", "VARCHAR");
        JDBC_TYPE_MAP.put("ARRAY", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("MAP", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("TUPLE", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("JSON", "LONGVARCHAR");
        JDBC_TYPE_MAP.put("IPV4", "VARCHAR");
        JDBC_TYPE_MAP.put("IPV6", "VARCHAR");
    }

    /**
     * 可选的 ck-primary-key 字段名，用于手动指定逻辑主键列
     */
    private final String ckPrimaryKeyColumn;

    public ClickHouseDbProvider() {
        this(null);
    }

    public ClickHouseDbProvider(String ckPrimaryKeyColumn) {
        this.ckPrimaryKeyColumn = ckPrimaryKeyColumn;
    }

    @Override
    public String getDefaultDriverClass() {
        return "com.clickhouse.jdbc.ClickHouseDriver";
    }

    @Override
    public boolean isClickHouse() {
        return true;
    }

    @Override
    public List<String> getTableNames(Connection conn) {
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            List<String> tableNames = new ArrayList<>();
            try (ResultSet rs = metaData.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tableNames.add(rs.getString("TABLE_NAME"));
                }
            }
            return tableNames;
        } catch (Exception e) {
            throw new RuntimeException("获取 ClickHouse 表名失败", e);
        }
    }

    @Override
    public TableMeta getTableMeta(Connection conn, String dbName, String tableName) {
        Map<String, ColumnInfo> tableFields = new LinkedHashMap<>();
        List<String> pkFields = new ArrayList<>();
        try {
            PrintUtil.out(YELLOW, "数据库: " + dbName + "  表名: " + tableName);

            // ClickHouse JDBC metadata 可能返回空的主键信息
            DatabaseMetaData dbMetaData = conn.getMetaData();
            try (ResultSet rs = dbMetaData.getPrimaryKeys(null, null, tableName)) {
                while (rs != null && rs.next()) {
                    pkFields.add(rs.getString(4).toLowerCase());
                }
            }

            PrintUtil.out(GREEN, ">>> 列名称 / SQL类型 / Java类型 / 主键 / 备注 / 可空");
            String firstColumn = null;
            try (Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
                 ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName + " LIMIT 0")) {
                ResultSetMetaData rsMetaData = rs.getMetaData();
                for (int idx = 1; idx <= rsMetaData.getColumnCount(); idx++) {
                    String colName = rsMetaData.getColumnName(idx);
                    if (firstColumn == null) {
                        firstColumn = colName;
                    }
                    try (ResultSet column = dbMetaData.getColumns(null, null, tableName, colName)) {
                        String typeName = "";
                        String remarks = "";
                        if (column.next()) {
                            typeName = column.getString("TYPE_NAME");
                            remarks = column.getString("REMARKS");
                        }
                        boolean nullable = ResultSetMetaData.columnNullable == rsMetaData.isNullable(idx);
                        String jdbcClassName = rsMetaData.getColumnClassName(idx);
                        String javaType = DbUtil.fixTimeType(jdbcClassName);
                        tableFields.put(colName.toLowerCase(),
                                new ColumnInfo(colName.toLowerCase(), javaType, typeName, remarks, nullable));
                        PrintUtil.out(GREEN, "--> " + colName.toLowerCase()
                                + "\t" + typeName
                                + "\t" + javaType
                                + "\t" + pkFields.contains(colName.toLowerCase())
                                + "\t" + remarks
                                + "\t" + nullable);
                    }
                }
            }

            // 无主键时按以下优先级选择逻辑主键：配置指定列 > 第一个列
            if (pkFields.isEmpty()) {
                if (StringUtils.isNotBlank(ckPrimaryKeyColumn) && tableFields.containsKey(ckPrimaryKeyColumn.toLowerCase())) {
                    pkFields.add(ckPrimaryKeyColumn.toLowerCase());
                    PrintUtil.out(YELLOW, tableName + " 使用 ck-primary-key 指定列作为逻辑主键: " + ckPrimaryKeyColumn);
                } else if (firstColumn != null) {
                    pkFields.add(firstColumn.toLowerCase());
                    PrintUtil.out(YELLOW, tableName + " 无主键，使用第一列作为逻辑主键: " + firstColumn);
                } else {
                    PrintUtil.out(RED, tableName + " 无列信息，跳过");
                    return null;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("获取 ClickHouse 表元数据失败", e);
        }
        return new TableMeta(pkFields, tableFields);
    }

    @Override
    public String toJdbcType(String chType) {
        if (StringUtils.isBlank(chType)) {
            return "VARCHAR";
        }
        String upper = chType.toUpperCase().trim().replace("NULLABLE(", "").replace(")", "");
        int paren = upper.indexOf('(');
        if (paren > 0) {
            upper = upper.substring(0, paren);
        }
        return JDBC_TYPE_MAP.getOrDefault(upper, upper);
    }
}
