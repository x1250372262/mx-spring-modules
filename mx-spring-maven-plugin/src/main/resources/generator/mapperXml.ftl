<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="${mapperPackageName}.I${modelName}Mapper">

    <resultMap id="BaseResultMap" type="${entityFullClassName}">
        <id property="${primaryKeyName}" column="${primaryKeyColumnName}" jdbcType="${primaryKeyJdbcType}"/>
        <#list columnList as col>
            <#if !col.isPrimaryKey>
                <result property="${col.varName}" column="${col.columnName}" jdbcType="${col.jdbcType}"/>
            </#if>
        </#list>
    </resultMap>

    <sql id="Base_Column_List">
        <#list columnList as col>${col.columnName}<#sep>, </#sep></#list>
    </sql>


</mapper>
