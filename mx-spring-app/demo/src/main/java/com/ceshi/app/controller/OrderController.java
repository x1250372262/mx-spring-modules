package com.ceshi.app.controller;

import com.ceshi.app.service.IOrderService;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.security.base.annotation.NoLogin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxRestController
@RequestMapping("/order")
@NoLogin
@RequiredArgsConstructor
public class OrderController {

    private final IOrderService iOrderService;

    @GetMapping("/test")
    public MxResult test(String name) {
        return MxResult.okData(name).attr("age", 11);
    }

    @GetMapping("/list")
    public MxResult list(String productName, PageDTO pageDTO) {
        return iOrderService.list(productName, pageDTO.toBean());
    }

    @PostMapping("/create")
    public MxResult create(@NotBlank(message = "产品id不能为空")
                           String productId,
                           @NotNull(message = "单价不能为空")
                           Long price,
                           @NotNull(message = "数量不能为空")
                           Integer num) {
        return iOrderService.create(productId, price, num);
    }


    @GetMapping("/detail/{id}")
    public MxResult detail(@PathVariable String id) {
        return iOrderService.detail(id);
    }


}
