package com.mx.spring.dev.support.page;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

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

}
