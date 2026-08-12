package com.ceshi.app.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ceshi.app.mapper.IProductMapper;
import com.ceshi.app.model.Product;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;
import com.mx.spring.security.base.annotation.NoLogin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxRestController
@RequestMapping("/sort")
@NoLogin
@RequiredArgsConstructor
@Slf4j
public class SortController {

    private final IProductMapper iProductMapper;


    @GetMapping("/test")
    public MxResult test(String productName, PageDTO pageDTO) {
        PageBean pageBean = pageDTO.toBean();
        pageBean.setAllowedSortFields(List.of("productName","createTime"));
        pageBean.setOrderFieldMapping(Map.of("productName", "convert(name using gbk) collate gbk_chinese_ci"));
        //select * from product order by name
        Page<Product> result = iProductMapper.findAll(productName, PageHelper.in(pageBean));
        return MxResult.okData(PageHelper.out(result));
    }


}
