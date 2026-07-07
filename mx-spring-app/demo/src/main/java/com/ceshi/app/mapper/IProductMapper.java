package com.ceshi.app.mapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ceshi.app.model.Product;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;

/**
 * mx_product Mapper
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Mapper
public interface IProductMapper extends MxBaseMapper<Product> {

    @Override
    default SFunction<Product, ?> pkField() {
        return Product::getId;
    }

    default Pages<Product> findAll(String name, Page<Product> page) {
        return selectPage(lambdaQuery().like(StringUtils.isNotBlank(name), Product::getName, name), page);
    }

    default Product findByName(String name) {
        return selectOne(lambdaQuery().eq(Product::getName, name));
    }

    default Product findByNameNotId(String id, String name) {
        return selectOne(lambdaQuery().eq(Product::getName, name).ne(Product::getId, id));
    }
}
