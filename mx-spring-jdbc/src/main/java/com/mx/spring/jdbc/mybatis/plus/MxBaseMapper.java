package com.mx.spring.jdbc.mybatis.plus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 通用mapper
 */
public interface MxBaseMapper<T> extends BaseMapper<T> {

    SFunction<T, ?> pkField();

    /**
     * 获取 LambdaQueryWrapper，无需传入实体类
     */
    default LambdaQueryWrapper<T> lambdaQuery() {
        return new LambdaQueryWrapper<>();
    }

    /**
     * 获取普通 QueryWrapper
     */
    default QueryWrapper<T> queryWrapper() {
        return new QueryWrapper<>();
    }

    /**
     * 获取 LambdaUpdateWrapper，无需传入实体类
     */
    default LambdaUpdateWrapper<T> lambdaUpdate() {
        return new LambdaUpdateWrapper<>();
    }

    /**
     * 获取普通 UpdateWrapper
     */
    default UpdateWrapper<T> updateWrapper() {
        return new UpdateWrapper<>();
    }

    /**
     * 查询所有
     */
    default List<T> selectList(LambdaQueryWrapper<T> lambdaQueryWrapper, List<SFunction<T, ?>> columns) {
        return this.selectList(lambdaQueryWrapper.select(columns));
    }


    /**
     * 查询所有
     */
    default List<T> selectList() {
        return this.selectList(lambdaQuery());
    }

    /**
     * 查询所有
     */
    default Page<T> selectPage(List<SFunction<T, ?>> columns, Page<T> page) {
        return this.selectPage(page, lambdaQuery().select(columns));
    }

    /**
     * 查询所有
     */
    default Page<T> selectPage(Page<T> page) {
        return this.selectPage(page, lambdaQuery());
    }

    /**
     * 查询所有
     */
    default Pages<T> selectPage(LambdaQueryWrapper<T> wrapper, Page<T> page) {
        Page<T> obj = this.selectPage(page, wrapper);
        if (obj == null) {
            return null;
        }
        return PageHelper.out(obj);
    }

    /**
     * 查询所有
     */
    default Pages<T> selectPage(LambdaQueryWrapper<T> wrapper, List<SFunction<T, ?>> columns, Page<T> page) {
        wrapper.select(columns);
        Page<T> obj = this.selectPage(page, wrapper);
        if (obj == null) {
            return null;
        }
        return PageHelper.out(obj);
    }


    /**
     * 查询所有
     */
    default <V> Pages<V> selectVoPage(LambdaQueryWrapper<T> wrapper, Supplier<V> target, List<SFunction<T, ?>> columns, Page<T> page) {
        wrapper.select(columns);
        Page<T> obj = this.selectPage(page, wrapper);
        if (obj == null) {
            return null;
        }
        return PageHelper.out(obj, target);
    }

    /**
     * 根据id查询
     */
    default T selectById(String id, SFunction<T, ?> idField, List<SFunction<T, ?>> columns) {
        return this.selectOne(lambdaQuery().eq(idField, id).select(columns));
    }

    /**
     * 根据id查询
     */
    default T selectById(String id, List<SFunction<T, ?>> columns) {
        return selectById(id, pkField(), columns);
    }

    /**
     * 查询指定字段（Lambda 方式）
     */
    default T selectOne(LambdaQueryWrapper<T> wrapper, List<SFunction<T, ?>> columns) {
        wrapper.select(columns);
        return this.selectOne(wrapper);
    }

    /**
     * 根据ID查询单个VO对象并将其转换为指定的VO类
     *
     * @param id     主键ID
     * @param target 要转换的VO类
     * @return 查询到的单个VO对象，经过转换为指定的VO类后返回
     */
    default <V> V selectVoById(Serializable id, Supplier<V> target) {
        T obj = this.selectById(id);
        if (obj == null) {
            return null;
        }
        return BeanUtil.copy(obj, target);
    }

    /**
     * 更新指定字段（Lambda 方式）
     */
    default int update(T entity, SFunction<T, ?> pkField, List<SFunction<T, ?>> columns) {
        LambdaUpdateWrapper<T> uw = lambdaUpdate();
        for (SFunction<T, ?> column : columns) {
            uw.set(column, column.apply(entity));
        }
        uw.eq(pkField(), pkField.apply(entity));
        return this.update(null, uw);
    }

    /**
     * 更新指定字段（Lambda 方式）
     */
    default int update(T entity, List<SFunction<T, ?>> columns) {
        return update(entity, pkField(), columns);
    }

    /**
     * 批量插入实体对象集合
     *
     * @param entityList 实体对象集合
     * @return 插入操作是否成功的布尔值
     */
    default boolean insertBatch(Collection<T> entityList) {
        return Db.saveBatch(entityList);
    }

    /**
     * 批量插入实体对象集合并指定批处理大小
     *
     * @param entityList 实体对象集合
     * @param batchSize  批处理大小
     * @return 插入操作是否成功的布尔值
     */
    default boolean insertBatch(Collection<T> entityList, int batchSize) {
        return Db.saveBatch(entityList, batchSize);
    }

    /**
     * 批量根据ID更新实体对象集合
     *
     * @param entityList 实体对象集合
     * @return 更新操作是否成功的布尔值
     */
    default boolean updateBatch(Collection<T> entityList) {
        return Db.updateBatchById(entityList);
    }

    /**
     * 批量根据ID更新实体对象集合并指定批处理大小
     *
     * @param entityList 实体对象集合
     * @param batchSize  批处理大小
     * @return 更新操作是否成功的布尔值
     */
    default boolean updateBatch(Collection<T> entityList, int batchSize) {
        return Db.updateBatchById(entityList, batchSize);
    }
}
