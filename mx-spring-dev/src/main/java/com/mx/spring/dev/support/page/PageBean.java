package com.mx.spring.dev.support.page;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 分页bean
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 页码
     */
    private Integer page;

    /**
     * 每页显示多少
     */
    private Integer pageSize;

    /**
     * 排序列a,b,c
     */
    private String orderField;

    /**
     * 排序方式 desc,asc,asc  如果为空 则所有默认都是asc 注意排序方式和排序列顺序一致
     */
    private String orderSort;

    // 1. 白名单：存放允许直接排序的普通字段
    private List<String> allowedSortFields;

    // 新增：用于在 Service 层替换复杂排序表达式的映射
    private Map<String, String> orderFieldMapping;

    public PageBean(Integer page, Integer pageSize, String orderField, String orderSort) {
        this.page = page;
        this.pageSize = pageSize;
        this.orderField = orderField;
        this.orderSort = orderSort;
    }

    public PageBean(Integer page, Integer pageSize) {
        this.page = page;
        this.pageSize = pageSize;
    }

    /**
     * 设置排序字段映射
     *
     * @param alias          前端传入的别名
     * @param realExpression 真实的 SQL 排序表达式
     */
    public PageBean addOrderMapping(String alias, String realExpression) {
        if (this.orderFieldMapping == null) {
            this.orderFieldMapping = new HashMap<>();
        }
        this.orderFieldMapping.put(alias, realExpression);
        return this;
    }

    /**
     * 添加允许的普通排序字段
     */
    public PageBean addAllowedSortField(String fieldName) {
        if (this.allowedSortFields == null) {
            this.allowedSortFields = new ArrayList<>();
        }
        this.allowedSortFields.add(fieldName);
        return this;
    }

    public void applyDefaultSort(String defaultField, String defaultSort) {
        if (StringUtils.isBlank(this.orderField) && StringUtils.isNotBlank(defaultField)) {
            this.orderField = defaultField;
            this.orderSort = defaultSort;
        }
    }

}
