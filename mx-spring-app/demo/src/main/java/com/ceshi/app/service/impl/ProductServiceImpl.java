package com.ceshi.app.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ceshi.app.mapper.IProductMapper;
import com.ceshi.app.model.Product;
import com.ceshi.app.service.IProductService;
import com.mx.spring.dev.exception.MxExceptionUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;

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
        Page<Product> productPages = iProductMapper.findAll(productName, PageHelper.in(pageBean));
        return MxResult.okData(PageHelper.out(productPages));
    }

    @Override
    public MxResult create(String name) {
        Product product = iProductMapper.findByName(name);
        if (product != null) {
            throw MxExceptionUtil.sameName();
        }
        product = Product.builder()
                .id(IdUtil.fastSimpleUUID())
                .name(name)
                .createTime(System.currentTimeMillis())
                .build();
        MxExceptionUtil.assertAffected(iProductMapper.insert(product));
        return MxResult.ok();
    }

    @Override
    public MxResult update(String id, String name) {
        Product product = iProductMapper.findByNameNotId(id, name);
        if (product != null) {
            throw MxExceptionUtil.sameName();
        }
        product = iProductMapper.selectById(id);
        if (product == null) {
            throw MxExceptionUtil.noData();
        }
        product.setName(name);
        product.setCreateTime(System.currentTimeMillis());
        MxExceptionUtil.assertAffected(iProductMapper.updateById(product));
        return MxResult.ok();
    }

    @Override
    public MxResult delete(String[] ids) {
        MxExceptionUtil.assertAffected(iProductMapper.deleteByIds(Arrays.asList(ids)));
        return MxResult.ok();
    }

    @Override
    public MxResult detail(String id) {
        Product product = iProductMapper.selectById(id);
        if (product == null) {
            throw MxExceptionUtil.noData();
        }
        return MxResult.okData(product);
    }
}
