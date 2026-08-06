package com.mx.maven.db;

import com.mx.maven.bean.TableMeta;

import java.sql.Connection;
import java.util.List;

/**
 * 数据库 Provider 抽象
 */
public interface DbProvider {

    List<String> getTableNames(Connection conn);

    TableMeta getTableMeta(Connection conn, String dbName, String tableName);

    String toJdbcType(String sqlTypeName);

    String getDefaultDriverClass();

    default boolean isClickHouse() {
        return false;
    }
}
