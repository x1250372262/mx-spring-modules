package com.mx.spring.jdbc.mybatis.plus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.mx.spring.dev.util.BeanUtil;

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
    default List<T> selectList() {
        return this.selectList(lambdaQuery());
    }


    /**
     * 查询所有
     */
    default Page<T> selectPage(Page<T> page) {
        return this.selectPage(page, lambdaQuery());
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
     * 安全获取单条记录（自动加 LIMIT 1，不抛异常）
     * 适用场景：明确知道可能有多条数据，但业务上只需要取第一条（如获取最新一条日志）
     */
    default T getSafeOne(QueryWrapper<T> queryWrapper) {
        return this.selectOne(queryWrapper.last("limit 1"));
    }

    /**
     * 安全获取单条记录（自动加 LIMIT 1，不抛异常）
     * 适用场景：明确知道可能有多条数据，但业务上只需要取第一条（如获取最新一条日志）
     */
    default T getSafeOne(LambdaQueryWrapper<T> queryWrapper) {
        return this.selectOne(queryWrapper.last("limit 1"));
    }

    /**
     * 安全获取单条记录（自动加 LIMIT 1，不抛异常）
     * 适用场景：明确知道可能有多条数据，但业务上只需要取第一条（如获取最新一条日志）
     */
    default T getSafeOne(SFunction<T, ?> sFunction, Object value) {
        return this.selectOne(lambdaQuery().eq(sFunction, value).last("limit 1"));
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
