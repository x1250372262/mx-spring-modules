package com.ceshi.app.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ceshi.app.mapper.IOrderMapper;
import com.ceshi.app.model.Order;
import com.ceshi.app.service.IOrderService;
import com.ceshi.app.vo.OrderVO;
import com.mx.spring.dev.exception.MxExceptionUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@RequiredArgsConstructor
@Service
public class OrderServiceImpl implements IOrderService {

    private final IOrderMapper iOrderMapper;

    @Override
    public MxResult list(String productName, PageBean pageBean) {
        Page<OrderVO> orderVOPage = iOrderMapper.findAll(productName, PageHelper.in(pageBean));
        return MxResult.okData(PageHelper.out(orderVOPage));
    }

    @Override
    public MxResult create(String productId, Long price, Integer num) {
        Order order = Order.builder()
                .id(IdUtil.fastSimpleUUID())
                .productId(productId)
                .price(price)
                .num(num)
                .totalPrice(NumberUtil.mul(price, num).longValue())
                .createTime(System.currentTimeMillis())
                .build();
        MxExceptionUtil.assertAffected(iOrderMapper.insert(order));
        return MxResult.ok();
    }

    @Override
    public MxResult detail(String id) {
        OrderVO orderVO = iOrderMapper.findById(id);
        if (orderVO == null) {
            throw MxExceptionUtil.noData();
        }
        return MxResult.okData(orderVO);
    }
}
