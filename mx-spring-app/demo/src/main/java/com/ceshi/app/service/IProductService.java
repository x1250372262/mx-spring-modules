package com.ceshi.app.service;

import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
public interface IProductService {

    MxResult list(String productName, PageBean pageBean);

    MxResult create(String name);

    MxResult update(String id, String name);

    MxResult delete(String[] ids);

    MxResult detail(String id);
}
