package com.mx.maven.bean;

import com.mx.maven.util.ModelUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @Author: mengxiang.
 * @create: 2021-09-30 09:21
 * @Description: 列对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColumnInfo {

    private String columnName;
    private String columnType;
    private String jdbcType;
    private String comment;
    private boolean nullable;

    public Attr toAttr() {
        return new Attr(getColumnType(), StringUtils.uncapitalize(ModelUtil.propertyNameToFieldName(getColumnName().toLowerCase())), getColumnName(), getJdbcType(), getComment(), isNullable());
    }
}
