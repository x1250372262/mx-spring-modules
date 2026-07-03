package com.mx.spring.dev.support.page;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 分页结果
 */
@Data
public class Pages<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前页码
     */
    private long pageNum;

    /**
     * 每页数量
     */
    private long pageSize;

    /**
     * 总页数
     */
    private long pageCount;

    /**
     * 总条数
     */
    private long recordCount;

    /**
     * 数据
     */
    private List<T> resultData;

    public Pages() {
    }

    public Pages(long pageNum, long pageSize, long pageCount, long recordCount, List<T> resultData) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.pageCount = pageCount;
        this.recordCount = recordCount;
        this.resultData = resultData;
    }

    public Pages(long pageNum, long pageSize, long pageCount, long recordCount) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.pageCount = pageCount;
        this.recordCount = recordCount;
    }

    /** 从 MyBatis-Plus IPage 转换 */
    public static <T> Pages<T> from(IPage<T> page) {
        return new Pages<>(page.getCurrent(), page.getSize(),
                page.getPages(), page.getTotal(), page.getRecords());
    }
}
