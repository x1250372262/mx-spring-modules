package com.mx.maven.db;

/**
 * 根据 db-type 配置返回对应的 DbProvider 实现
 */
public class DbProviderFactory {

    public static DbProvider create(String dbType, String ckPrimaryKeyColumn) {
        if ("clickhouse".equalsIgnoreCase(dbType)) {
            return new ClickHouseDbProvider(ckPrimaryKeyColumn);
        }
        return new MysqlDbProvider();
    }
}
