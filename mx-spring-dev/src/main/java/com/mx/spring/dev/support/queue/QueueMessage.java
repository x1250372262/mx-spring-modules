package com.mx.spring.dev.support.queue;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 消息信封：携带实体、操作类型、实体标识
 * <p>
 * 使用方式：
 * <pre>
 * // 新增：传完整实体
 * StoreMessage.insert("order", orderEntity)
 *
 * // 修改：实体只设 ID + 要改的字段，MP 默认 NOT_NULL 策略只更新非 null 字段
 * StoreMessage.update("order", new Order().setId("xxx").setStatus(1))
 * </pre>
 */
@Getter
public class QueueMessage<T> {

    /**
     * 对象
     */
    private final T entity;

    /**
     * 动作
     */
    private final Action action;

    /**
     * 别名 默认类型
     */
    private final String alias;

    private QueueMessage(T entity, Action action, String alias) {
        this.entity = entity;
        this.action = action;
        this.alias = StringUtils.defaultIfBlank(alias, entity.getClass().getSimpleName());
    }

    /**
     * 构造「新增」消息
     */
    public static <T> QueueMessage<T> insert(String alias, T entity) {
        return new QueueMessage<>(entity, Action.INSERT, alias);
    }

    /**
     * 构造「修改」消息
     * 实体只需设置 ID + 要修改的字段，其他字段留 null，MP 只更新非 null 字段
     */
    public static <T> QueueMessage<T> update(String alias, T entity) {
        return new QueueMessage<>(entity, Action.UPDATE, alias);
    }

    /**
     * 构造「新增」消息
     */
    public static <T> QueueMessage<T> insert(T entity) {
        return insert(null, entity);
    }

    /**
     * 构造「修改」消息
     * 实体只需设置 ID + 要修改的字段，其他字段留 null，MP 只更新非 null 字段
     */
    public static <T> QueueMessage<T> update(T entity) {
        return update(null, entity);
    }


    /**
     * 动作
     */
    public enum Action {

        /**
         * 添加
         */
        INSERT,
        /**
         * 修改
         */
        UPDATE
    }
}
