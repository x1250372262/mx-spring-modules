package com.ceshi.app.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ceshi.app.mapper.IProductMapper;
import com.ceshi.app.model.Product;
import com.ceshi.app.service.IProductService;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements IProductService {

    private final IProductMapper iProductMapper;

    @Override
    public MxResult list(String productName, PageBean pageBean) {
        Pages<Product> productPages = iProductMapper.findAll(productName, PageHelper.in(pageBean));
        return MxResult.okData(productPages);
    }

    @Override
    public MxResult create(String name) {
        Product product = iProductMapper.findByName(name);
        if (product != null) {
            return MxResult.sameName();
        }
        product = Product.builder()
                .id(IdUtil.fastSimpleUUID())
                .name(name)
                .createTime(System.currentTimeMillis())
                .build();
        int result = iProductMapper.insert(product);
        return MxResult.result(result);
    }

    @Override
    public MxResult update(String id, String name) {
        Product product = iProductMapper.findByNameNotId(id, name);
        if (product != null) {
            return MxResult.sameName();
        }
        product = iProductMapper.selectById(id);
        if (product == null) {
            return MxResult.noData();
        }
        product.setName(name);
        product.setCreateTime(System.currentTimeMillis());
        int result = iProductMapper.update(product, List.of(Product::getName));
//        int result = iProductMapper.updateById(product);1783048227237 1783048227237
        return MxResult.result(result);
    }

    @Override
    public MxResult delete(String[] ids) {
        int result = iProductMapper.deleteByIds(Arrays.asList(ids));
        return MxResult.result(result);
    }

    @Override
    public MxResult detail(String id) {
        Product product = iProductMapper.selectById(id);
        return MxResult.okData(product);
    }
}
