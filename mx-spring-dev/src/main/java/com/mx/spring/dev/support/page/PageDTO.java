package com.mx.spring.dev.support.page;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 分页dto
 */
@Data
@NoArgsConstructor
public class PageDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页显示多少
     */
    private Integer pageSize = 15;

    /**
     * 排序列a,b,c
     */
    private String orderField;

    /**
     * 排序方式 desc,asc,asc  如果为空 则所有默认都是asc 注意排序方式和排序列顺序一致
     */
    private String orderSort;

    public PageDTO(Integer page, Integer pageSize) {
        this.page = page;
        this.pageSize = pageSize;
    }

    public PageBean toBean() {
        return new PageBean(this.page, this.pageSize, this.orderField, this.orderSort);
    }
}
