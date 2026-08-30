package com.ceshi.app.controller;

import com.ceshi.app.model.Product;
import com.ceshi.app.service.IProductService;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.security.base.annotation.NoLogin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxRestController
@RequestMapping("/product")
@NoLogin
@RequiredArgsConstructor
public class ProductController {

    private final IProductService iProductService;

    @GetMapping("/list")
    public MxResult list(String productName, PageDTO pageDTO) {
        return MxResult.okData(iProductService.list(productName, pageDTO.toBean())).attr("a",1);
    }

    @PostMapping("/create")
    public MxResult create(@NotBlank(message = "名称不能为空")
                       String name) {
        iProductService.create(name);
        return MxResult.ok();
    }

    @PostMapping("/update/{id}")
    public MxResult update(@PathVariable String id,
                           @NotBlank(message = "名称不能为空")
                           String name) {
        return iProductService.update(id, name);
    }

    @GetMapping("/detail")
    public MxResult detail(String id) {
        return iProductService.detail(id);
    }

    @PostMapping("/detail/post")
    public MxResult detailP(String id) {
        return iProductService.detail(id);
    }



    @PostMapping("/delete")
    public MxResult delete(@NotEmpty(message = "ids不能为空")
                           @RequestParam(value = "ids[]", required = false) String[] ids) {
        return iProductService.delete(ids);
    }

}
