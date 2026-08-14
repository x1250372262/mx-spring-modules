package com.mx.spring.jdbc.queue;

import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @param <T> 实体类型
 * @Author: xujianpeng.
 * @Date 2026/8/13.
 * @Description: 队列消息
 */
@Getter
@RequiredArgsConstructor
public class QueueMessage<T> {

    private final Type type;

    private final T entity;

    private final MxBaseMapper<T> mapper;

    /**
     * 构造「添加」消息。
     */
    public static <T> QueueMessage<T> add(T entity, MxBaseMapper<T> mapper) {
        return new QueueMessage<>(Type.ADD, entity, mapper);
    }

    /**
     * 构造「修改」消息。
     *
     */
    public static <T> QueueMessage<T> update(T entity, MxBaseMapper<T> mapper) {
        return new QueueMessage<>(Type.UPDATE, entity, mapper);
    }

    public boolean check(){
        return entity != null && mapper != null;
    }


    /**
     * 操作类型：添加 / 修改
     */
    public enum Type {
        /**
         * 添加
         */
        ADD,

        /**
         * 修改
         */
        UPDATE
    }
}
