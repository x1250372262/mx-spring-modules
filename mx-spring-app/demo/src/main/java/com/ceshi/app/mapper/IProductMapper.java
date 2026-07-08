package com.ceshi.app.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ceshi.app.model.Product;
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


    default Page<Product> findAll(String name, Page<Product> page) {
        return selectPage(page, lambdaQuery().like(StringUtils.isNotBlank(name), Product::getName, name));
    }

    default Product findByName(String name) {
        return getSafeOne(lambdaQuery().eq(Product::getName, name));
    }

    default Product findByNameNotId(String id, String name) {
        return getSafeOne(lambdaQuery().eq(Product::getName, name).ne(Product::getId, id));
    }
}
