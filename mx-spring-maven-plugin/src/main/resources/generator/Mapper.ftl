package ${mapperPackageName};

import ${entityFullClassName};
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
<#if isClickHouse>
    import com.mx.spring.jdbc.clickhouse.annotation.ClickHouse;
</#if>
import org.apache.ibatis.annotations.Mapper;

/**
* ${modelName} Mapper
*
* @author mx-maven-plugin
* @date ${createTime?string("yyyy/MM/dd")}
*/
@Mapper
<#if isClickHouse>
    @ClickHouse
</#if>
public interface I${modelName}Mapper extends MxBaseMapper<${modelName}> {

}

