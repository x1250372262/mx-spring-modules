package com.mx.spring.jdbc.mybatis.plus.page;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.jdbc.mybatis.plus.util.MpBeanUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 分页工具类
 */
public class PageHelper {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

    public static <T> Page<T> in(PageBean pageBean) {
        if (pageBean == null) {
            return new Page<>(DEFAULT_PAGE, DEFAULT_PAGE_SIZE);
        }
        Integer pageNum = ObjectUtil.defaultIfNull(pageBean.getPage(), DEFAULT_PAGE);
        Integer pageSize = ObjectUtil.defaultIfNull(pageBean.getPageSize(), DEFAULT_PAGE_SIZE);
        if (pageNum <= 0) {
            pageNum = DEFAULT_PAGE;
        }
        Page<T> page = new Page<>(pageNum, pageSize);
        String orderField = pageBean.getOrderField();
        //默认正序
        String orderSort = StringUtils.defaultIfBlank(pageBean.getOrderSort(), "ASC");
        if (StringUtils.isNotBlank(orderField)) {
            List<OrderItem> orderItems = buildOrderItem(orderField.split(StrUtil.COMMA), orderSort.split(StrUtil.COMMA));
            if (CollUtil.isNotEmpty(orderItems)) {
                page.addOrder(orderItems);
            }
        }
        return page;
    }

    /**
     * 构建排序
     * <p>
     * 支持的用法如下:
     * {order:"asc,asc",field:"id,name"} order by id asc,name asc
     * {order:"asc,desc",field:"id,createTime"} order by id asc,create_time desc
     */
    private static List<OrderItem> buildOrderItem(String[] fieldArray, String[] orderArray) {
        List<OrderItem> list = new ArrayList<>();
        for (int i = 0; i < fieldArray.length; i++) {
            String orderField = fieldArray[i];
            String orderSort = StringUtils.upperCase(orderArray.length == 1 ? orderArray[0] : orderArray[i]);
            if ("DESC".equals(orderSort)) {
                list.add(OrderItem.desc(orderField));
            } else {
                list.add(OrderItem.asc(orderField));
            }
        }
        return list;
    }

    public static <S, T> Pages<T> out(Page<S> sources, Supplier<T> target) throws MxException {
        if (sources == null) {
            return new Pages<>();
        }
        return MpBeanUtil.copyPage(sources, target);
    }

    /** 从 MyBatis-Plus IPage 转换 */
    public static <T> Pages<T> out(IPage<T> page) {
        if (page == null) {
            return new Pages<>();
        }
        return new Pages<>(page.getCurrent(), page.getSize(),
                page.getPages(), page.getTotal(), page.getRecords());
    }
}
