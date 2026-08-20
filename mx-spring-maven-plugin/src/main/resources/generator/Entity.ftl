package ${packageName};

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
* ${tableName}
*
* @author mx-maven-plugin
* @date ${createTime?string("yyyy/MM/dd")}
*/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = ${modelName}.TABLE_NAME, keepGlobalPrefix = true)
public class ${modelName} implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final String TABLE_NAME = "${tableName}";

<#list fieldList as field>
    /** ${field.comment} */
    <#if field.varName == primaryKeyName>
    @TableId(value = Fields.${field.columnName?upper_case}, type = IdType.${idType})
    <#else>
    @TableField(value = Fields.${field.columnName?upper_case}<#if keepGlobalFormat>, keepGlobalFormat = true</#if>)
    </#if>
    private ${field.varType} ${field.varName};

</#list>

    public static class Fields {
    <#list fieldConstantList as field>
        public static final ${field.varType} ${field.varName} = "${field.columnName}";
    </#list>
    }

}
