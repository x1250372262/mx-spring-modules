package com.ceshi.app.service;

import com.ceshi.app.model.Product;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
public interface IProductService {

    Pages<Product> list(String productName, PageBean pageBean);

    void create(String name);

    MxResult update(String id, String name);

    MxResult delete(String[] ids);

    MxResult detail(String id);
}
