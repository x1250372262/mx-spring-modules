package com.mx.spring.excel.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;

/**
 * @author mengxiang
 * @Description: 多Sheet导出数据包装
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SheetData<T> {
    /**
     * Sheet名称
     */
    private String sheetName;
    /**
     * 数据类
     */
    private Class<T> head;
    /**
     * 数据集合
     */
    private Collection<T> data;
}
