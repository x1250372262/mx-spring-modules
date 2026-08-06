package com.mx.maven.generator;

import cn.hutool.core.collection.CollUtil;
import com.mx.maven.bean.Attr;
import com.mx.maven.bean.ColumnInfo;
import com.mx.maven.bean.TableMeta;
import com.mx.maven.db.DbProvider;
import com.mx.maven.db.DbProviderFactory;
import com.mx.maven.util.DbUtil;
import com.mx.maven.util.ModelUtil;
import com.mx.maven.util.PrintUtil;
import com.mx.maven.util.YmlUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;

import java.sql.Connection;
import java.util.*;

import static com.mx.maven.constants.FtlTemplatesConstant.*;
import static com.mx.maven.constants.MapConstant.*;
import static org.fusesource.jansi.Ansi.Color.YELLOW;

/**
 * 实体类 + Mapper 代码生成器
 *
 * @Author: mengxiang.
 */
@Slf4j
@Mojo(name = "entity")
public class EntityGeneratorMojo extends BaseGeneratorMojo {

    private static final String DEFAULT_XML_PATH = "mapper";
    private static final String DEFAULT_BASE_MAPPER = "com.mx.spring.jdbc.mybatis.plus.MxBaseMapper";

    @Override
    public void execute() throws MojoExecutionException {
        Map<String, Object> dsYml = YmlUtil.getSection("mx.plugin.datasource");
        Map<String, Object> entityYml = YmlUtil.getSection("mx.plugin.entity");
        Map<String, Object> mapperYml = YmlUtil.getSection("mx.plugin.mapper");

        String dbType = YmlUtil.getStr(dsYml, "db-type", "mysql");
        String driverClass = YmlUtil.getStr(dsYml, "driver-class-name");
        String url = YmlUtil.getStr(dsYml, "url");
        String username = YmlUtil.getStr(dsYml, "username");
        String password = YmlUtil.getStr(dsYml, "password");
        if (StringUtils.isBlank(url) || StringUtils.isBlank(username)) {
            throw new RuntimeException("mx.plugin.datasource 配置不完整");
        }

        String ckPrimaryKeyColumn = YmlUtil.getStr(entityYml, "ck-primary-key");

        DbProvider dbProvider = DbProviderFactory.create(dbType, ckPrimaryKeyColumn);
        if (StringUtils.isBlank(driverClass)) {
            driverClass = dbProvider.getDefaultDriverClass();
        }

        String dbName = YmlUtil.getStr(entityYml, "db-name");
        if (StringUtils.isBlank(dbName)) {
            throw new RuntimeException("mx.plugin.entity.db-name 不能为空");
        }
        String packageName = YmlUtil.getStr(entityYml, "package-name");
        if (StringUtils.isBlank(packageName)) {
            throw new RuntimeException("mx.plugin.entity.package-name 不能为空");
        }
        String entityOutputDir = YmlUtil.getStr(entityYml, "output-dir");
        String idType = YmlUtil.getStr(entityYml, "id-type", "INPUT");
        String tablePrefix = YmlUtil.getStr(entityYml, "table-prefix", "");
        String tableListStr = YmlUtil.getStr(entityYml, "table-list", "");
        String tableExcludeStr = YmlUtil.getStr(entityYml, "table-exclude-list", "");
        boolean generateMapper = YmlUtil.getBool(entityYml, "generate-mapper", false);
        boolean keepGlobalFormat = YmlUtil.getBool(entityYml, "keep-global-format", false);

        List<MapperTarget> mapperTargets = buildMapperTargets(mapperYml, generateMapper);

        String[] prefixes = StringUtils.split(tablePrefix, '|');
        List<String> tableExcludeList = new ArrayList<>();
        String[] excludeArr = StringUtils.split(StringUtils.defaultIfBlank(tableExcludeStr, "").toLowerCase(), "|");
        if (excludeArr != null) {
            tableExcludeList.addAll(Arrays.asList(excludeArr));
        }
        List<String> tableList = new ArrayList<>();
        String[] tableArr = StringUtils.split(StringUtils.defaultIfBlank(tableListStr, ""), "|");
        if (tableArr != null) {
            tableList.addAll(Arrays.asList(tableArr));
        }

        try (Connection conn = DbUtil.connection(driverClass, url, username, password)) {
            if (CollUtil.isEmpty(tableList)) {
                tableList = dbProvider.getTableNames(conn);
            }
            if (CollUtil.isEmpty(tableList)) {
                PrintUtil.out(YELLOW, "未找到任何数据表");
                return;
            }
            for (String tableName : tableList) {
                if (tableExcludeList.contains(tableName)) {
                    continue;
                }
                TableMeta tableMeta = dbProvider.getTableMeta(conn, dbName, tableName);
                if (tableMeta == null) {
                    continue;
                }
                String modelName = resolveModelName(tableName, prefixes);
                String rawTableName = stripPrefix(tableName, prefixes);
                buildModel(tableMeta, modelName, rawTableName, packageName, idType, entityOutputDir, keepGlobalFormat);
                if (generateMapper) {
                    for (MapperTarget target : mapperTargets) {
                        buildMapper(tableMeta, modelName, tableName, packageName,
                                target.packageName, target.baseMapper, target.xmlPath, target.outputDir, dbProvider);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<MapperTarget> buildMapperTargets(Map<String, Object> mapperYml, boolean generateMapper) {
        List<MapperTarget> targets = new ArrayList<>();
        if (!generateMapper) {
            return targets;
        }
        if (mapperYml.containsKey("package-name")) {
            String pkg = YmlUtil.getStr(mapperYml, "package-name");
            if (StringUtils.isBlank(pkg)) {
                throw new RuntimeException("mx.plugin.mapper.package-name 不能为空");
            }
            String dir = YmlUtil.getStr(mapperYml, "output-dir");
            String bm = YmlUtil.getStr(mapperYml, "base-mapper", DEFAULT_BASE_MAPPER);
            String xml = YmlUtil.getStr(mapperYml, "xml-path", DEFAULT_XML_PATH);
            targets.add(new MapperTarget(pkg, dir, xml, bm));
        } else {
            for (Map.Entry<String, Object> entry : mapperYml.entrySet()) {
                if (!(entry.getValue() instanceof Map)) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> targetMap = (Map<String, Object>) entry.getValue();
                String pkg = YmlUtil.getStr(targetMap, "package-name");
                if (StringUtils.isBlank(pkg)) {
                    throw new RuntimeException("mx.plugin.mapper." + entry.getKey() + ".package-name 不能为空");
                }
                String dir = YmlUtil.getStr(targetMap, "output-dir");
                String bm = YmlUtil.getStr(targetMap, "base-mapper", DEFAULT_BASE_MAPPER);
                String xml = YmlUtil.getStr(targetMap, "xml-path", DEFAULT_XML_PATH);
                targets.add(new MapperTarget(pkg, dir, xml, bm));
            }
        }
        if (targets.isEmpty()) {
            throw new RuntimeException("mx.plugin.mapper 至少需要配置一个目标");
        }
        return targets;
    }

    private void buildModel(TableMeta tableMeta, String modelName, String tableName,
                            String packageName, String idType, String baseDir,
                            boolean keepGlobalFormat) {
        Map<String, Object> propMap = baseProp();
        propMap.put(PACKAGE_NAME, packageName);
        propMap.put(TABLE_NAME, tableName);
        propMap.put(MODEL_NAME, modelName);
        propMap.put(ID_TYPE, idType);

        if (tableMeta.getPkSet().size() > 1) {
            throw new RuntimeException("暂不支持多主键: " + tableName);
        }
        String pkField = tableMeta.getPkSet().get(0);
        propMap.put(PRIMARY_KEY_NAME, StringUtils.uncapitalize(ModelUtil.propertyNameToFieldName(pkField)));
        propMap.put(KEEP_GLOBAL_FORMAT, keepGlobalFormat);

        List<Attr> fieldList = new ArrayList<>();
        List<Attr> fieldConstantList = new ArrayList<>();
        for (String key : tableMeta.getFieldMap().keySet()) {
            ColumnInfo ci = tableMeta.getFieldMap().get(key);
            Attr attr = ci.toAttr();
            fieldList.add(attr);
            fieldConstantList.add(new Attr("String", ci.getColumnName().toUpperCase(),
                    ci.getColumnName(), ci.getJdbcType(), ci.getComment(), ci.isNullable()));
        }
        propMap.put(FIELD_LIST, fieldList);
        propMap.put(FIELD_CONSTANT_LIST, fieldConstantList);

        outJavaFile(modelName + ".java", propMap, packageName, ENTITY, baseDir);
    }

    private void buildMapper(TableMeta tableMeta, String modelName, String tableName,
                             String entityPackageName, String mapperPackageName,
                             String baseMapper, String xmlPath, String baseDir,
                             DbProvider dbProvider) {
        String entityFullClassName = entityPackageName + "." + modelName;

        if (tableMeta.getPkSet().size() > 1) {
            throw new RuntimeException("暂不支持多主键: " + tableName);
        }
        String pkColumnName = tableMeta.getPkSet().get(0);
        String pkVarName = StringUtils.uncapitalize(ModelUtil.propertyNameToFieldName(pkColumnName));
        ColumnInfo pkColumnInfo = tableMeta.getFieldMap().get(pkColumnName);

        List<Map<String, Object>> columnList = new ArrayList<>();
        for (Map.Entry<String, ColumnInfo> entry : tableMeta.getFieldMap().entrySet()) {
            ColumnInfo ci = entry.getValue();
            Attr attr = ci.toAttr();
            Map<String, Object> col = new LinkedHashMap<>();
            col.put("varName", attr.getVarName());
            col.put("columnName", attr.getColumnName());
            col.put("jdbcType", dbProvider.toJdbcType(ci.getJdbcType()));
            col.put("varType", ci.getColumnType());
            col.put("isPrimaryKey", pkColumnName.equals(entry.getKey()));
            columnList.add(col);
        }

        Map<String, Object> propMap = baseProp();
        propMap.put(MAPPER_PACKAGE_NAME, mapperPackageName);
        propMap.put(ENTITY_FULL_CLASS_NAME, entityFullClassName);
        propMap.put(BASE_MAPPER, baseMapper);
        propMap.put(MODEL_NAME, modelName);
        propMap.put(PRIMARY_KEY_NAME, pkVarName);
        propMap.put(PRIMARY_KEY_COLUMN_NAME, pkColumnName);
        propMap.put(PRIMARY_KEY_JDBC_TYPE, pkColumnInfo != null ? dbProvider.toJdbcType(pkColumnInfo.getJdbcType()) : "VARCHAR");
        propMap.put(COLUMN_LIST, columnList);
        propMap.put("isClickHouse", dbProvider.isClickHouse());

        outJavaFile("I" + modelName + "Mapper.java", propMap, mapperPackageName, MAPPER, baseDir);
        outResourceFile(xmlPath, modelName + "Mapper.xml", propMap, MAPPER_XML, baseDir);
    }

    private String resolveModelName(String tableName, String[] prefixes) {
        return StringUtils.capitalize(ModelUtil.propertyNameToFieldName(stripPrefix(tableName, prefixes)));
    }

    private String stripPrefix(String tableName, String[] prefixes) {
        for (String prefix : prefixes) {
            if (StringUtils.isNotBlank(prefix) && tableName.startsWith(prefix)) {
                return tableName.substring(prefix.length());
            }
        }
        return tableName;
    }

    private static class MapperTarget {
        final String packageName;
        final String outputDir;
        final String xmlPath;
        final String baseMapper;

        MapperTarget(String packageName, String outputDir, String xmlPath, String baseMapper) {
            this.packageName = packageName;
            this.outputDir = outputDir;
            this.xmlPath = xmlPath;
            this.baseMapper = baseMapper;
        }
    }
}
