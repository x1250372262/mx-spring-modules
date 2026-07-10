package com.mx.spring.jdbc.mybatis.plus.page;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.jdbc.mybatis.plus.util.MpBeanUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private static final String ORDER_BY_DESC = "DESC";

    public static <T> Page<T> in(PageBean pageBean, String defaultOrderField, String defaultOrderSort) {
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
            List<OrderItem> orderItems = buildOrderItem(orderField.split(StrUtil.COMMA), orderSort.split(StrUtil.COMMA), pageBean.getOrderFieldMapping(), pageBean.getAllowedSortFields());
            if (CollUtil.isNotEmpty(orderItems)) {
                page.addOrder(orderItems);
            }
        } else {
            if (StringUtils.isNotBlank(defaultOrderField)) {
                defaultOrderSort = StringUtils.upperCase(defaultOrderSort);
                if (ORDER_BY_DESC.equals(defaultOrderSort)) {
                    page.addOrder(OrderItem.desc(defaultOrderField.trim()));
                } else {
                    page.addOrder(OrderItem.asc(defaultOrderField.trim()));
                }
            }
        }
        return page;
    }

    public static <T> Page<T> in(PageBean pageBean) {
        return in(pageBean, null, null);
    }

    /**
     * 构建排序
     * <p>
     * 支持的用法如下:
     * {order:"asc,asc",field:"id,name"} order by id asc,name asc
     * {order:"asc,desc",field:"id,createTime"} order by id asc,create_time desc
     */
    private static List<OrderItem> buildOrderItem(String[] fieldArray, String[] orderArray, Map<String, String> orderFieldMapping, List<String> allowedSortFields) {
        List<OrderItem> list = new ArrayList<>();
        for (int i = 0; i < fieldArray.length; i++) {
            String orderField = fieldArray[i].trim();
            // 如果白名单是空的，或者 当前字段不在白名单中，则跳过
            if (allowedSortFields == null || !allowedSortFields.contains(orderField)) {
                continue;
            }
            boolean isMapping = false;
            // 【核心修改】：如果配置了映射，则将前端传来的别名替换为真实的 SQL 表达式
            if (orderFieldMapping != null && orderFieldMapping.containsKey(orderField)) {
                orderField = orderFieldMapping.get(orderField);
                isMapping = true;
            }
            if(!isMapping){
                orderField = StrUtil.toUnderlineCase(orderField);
            }
            String orderSort = StringUtils.upperCase(orderArray.length == 1 ? orderArray[0] : orderArray[i]);
            if (ORDER_BY_DESC.equals(orderSort)) {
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

    /**
     * 从 MyBatis-Plus IPage 转换
     */
    public static <T> Pages<T> out(IPage<T> page) {
        if (page == null) {
            return new Pages<>();
        }
        return new Pages<>(page.getCurrent(), page.getSize(),
                page.getPages(), page.getTotal(), page.getRecords());
    }
}
