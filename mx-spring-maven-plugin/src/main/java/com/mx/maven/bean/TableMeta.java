package com.mx.maven.bean;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @create: 2021-09-30 09:21
 * @Description: 表元数据
 */
@Data
@AllArgsConstructor
public class TableMeta {

    private List<String> pkSet;
    private Map<String, ColumnInfo> fieldMap;

}
