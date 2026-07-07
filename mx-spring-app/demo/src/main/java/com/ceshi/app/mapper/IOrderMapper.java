package com.ceshi.app.mapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ceshi.app.model.Order;
import com.ceshi.app.vo.OrderVO;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * mx_order Mapper
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Mapper
public interface IOrderMapper extends MxBaseMapper<Order> {

    @Override
    default SFunction<Order, ?> pkField() {
        return Order::getId;
    }

    Page<OrderVO> findAll(@Param("productName") String productName, Page<Order> page);

    OrderVO findById(@Param("id") String id);
}
