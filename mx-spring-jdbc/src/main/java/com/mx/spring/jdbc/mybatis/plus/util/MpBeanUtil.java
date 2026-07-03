package com.mx.spring.jdbc.mybatis.plus.util;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.dev.util.BeanUtil;

import java.util.List;
import java.util.function.Supplier;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 复制bean工具类
 */
public class MpBeanUtil {

    /**
     * 复制Pages
     *
     * @param sources 要复制的
     * @param target  目标对象
     * @return 目标对象
     */
    public static <S, T> Pages<T> copyPage(Page<S> sources, Supplier<T> target) throws MxException {
        List<T> result = BeanUtil.copyList(sources.getRecords(), target);
        return new Pages<>(sources.getCurrent(), sources.getSize(), sources.getPages(), sources.getTotal(), result);
    }

}
